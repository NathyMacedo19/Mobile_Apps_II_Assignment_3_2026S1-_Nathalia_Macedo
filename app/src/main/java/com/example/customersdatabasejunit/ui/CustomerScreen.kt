package com.example.customersdatabasejunit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.customersdatabasejunit.model.Customer
import com.example.customersdatabasejunit.repository.DatabaseMode
import java.util.Locale

/**
 * Main screen: top bar, database selector (Room / Firebase) and three tabs:
 * Customers (table), Add Customer (data entry + validation) and Total Balance.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerScreen(
    viewModel: CustomerViewModel,
    sensorViewModel: SensorViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val tabTitles = listOf("Customers", "Add Customer", "Total Balance", "Sensor")

    val databaseMode by viewModel.databaseMode.collectAsState()
    val nameInput by viewModel.nameInput.collectAsState()
    val locationInput by viewModel.locationInput.collectAsState()
    val balanceInput by viewModel.balanceInput.collectAsState()
    val nameError by viewModel.nameError.collectAsState()
    val locationError by viewModel.locationError.collectAsState()
    val balanceError by viewModel.balanceError.collectAsState()
    val customerList by viewModel.customerList.collectAsState()
    val totalBalanceResult by viewModel.totalBalanceResult.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    val sensorValue by sensorViewModel.currentValue.collectAsState()
    val capturedValues by sensorViewModel.capturedValues.collectAsState()
    val sensorAverage by sensorViewModel.average.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Mobile Apps II - Customers Database",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "77742 Nathalia Macedo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // The Room / Firebase selector only matters for the database tabs
            if (selectedTabIndex != 3) {
                DatabaseSelector(
                    selectedMode = databaseMode,
                    onModeSelected = viewModel::setDatabaseMode,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            PrimaryScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                when (selectedTabIndex) {
                    0 -> CustomersSection(
                        customers = customerList,
                        databaseMode = databaseMode,
                        onPopulateInitial = viewModel::populateInitialData
                    )

                    1 -> AddCustomerSection(
                        nameInput = nameInput,
                        locationInput = locationInput,
                        balanceInput = balanceInput,
                        nameError = nameError,
                        locationError = locationError,
                        balanceError = balanceError,
                        onNameChange = viewModel::onNameChange,
                        onLocationChange = viewModel::onLocationChange,
                        onBalanceChange = viewModel::onBalanceChange,
                        onAddCustomer = viewModel::addCustomer
                    )

                    2 -> TotalBalanceSection(
                        customerCount = customerList.size,
                        totalBalance = totalBalanceResult,
                        onCalculateTotal = viewModel::calculateTotalBalance
                    )

                    3 -> SensorSection(
                        isAvailable = sensorViewModel.isSensorAvailable,
                        sensorName = sensorViewModel.sensorName,
                        unit = sensorViewModel.unit,
                        currentValue = sensorValue,
                        capturedValues = capturedValues,
                        average = sensorAverage,
                        onCapture = sensorViewModel::captureValue,
                        onClear = sensorViewModel::clearValues
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatabaseSelector(
    selectedMode: DatabaseMode,
    onModeSelected: (DatabaseMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(
        Triple(DatabaseMode.ROOM, "Room", Icons.Default.Storage),
        Triple(DatabaseMode.FIREBASE, "Firebase", Icons.Default.Cloud)
    )
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (mode, label, icon) ->
            SegmentedButton(
                selected = selectedMode == mode,
                onClick = { onModeSelected(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                icon = { Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp)) }
            ) {
                Text(label)
            }
        }
    }
}

/** Card with an icon + title header, used by every tab (same style as SimpleApp). */
@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            content()
        }
    }
}

@Composable
private fun InfoBox(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun CustomersSection(
    customers: List<Customer>,
    databaseMode: DatabaseMode,
    onPopulateInitial: () -> Unit
) {
    val source = if (databaseMode == DatabaseMode.ROOM) "Room (local SQLite)" else "Firebase Realtime Database"
    SectionCard(
        title = "Customers",
        icon = Icons.Default.People,
        description = "Records stored in $source."
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                CustomerRow("ID", "Name", "Location", "Balance", isHeader = true)
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                if (customers.isEmpty()) {
                    Text(
                        text = "No customers yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    customers.sortedBy { it.id }.forEach { c ->
                        CustomerRow(
                            id = c.id.toString(),
                            name = c.name,
                            location = c.location,
                            balance = formatMoney(c.balance)
                        )
                    }
                }
            }
        }

        OutlinedButton(onClick = onPopulateInitial, modifier = Modifier.fillMaxWidth()) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "Reset to initial 4 customers")
        }
    }
}

@Composable
private fun CustomerRow(
    id: String,
    name: String,
    location: String,
    balance: String,
    isHeader: Boolean = false
) {
    val weight = if (isHeader) FontWeight.Bold else FontWeight.Normal
    val style = MaterialTheme.typography.bodyMedium
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(id, modifier = Modifier.weight(0.12f), fontWeight = weight, style = style)
        Text(name, modifier = Modifier.weight(0.28f), fontWeight = weight, style = style)
        Text(location, modifier = Modifier.weight(0.32f), fontWeight = weight, style = style)
        Text(
            balance,
            modifier = Modifier.weight(0.28f),
            fontWeight = weight,
            style = style,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun AddCustomerSection(
    nameInput: String,
    locationInput: String,
    balanceInput: String,
    nameError: String?,
    locationError: String?,
    balanceError: String?,
    onNameChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onBalanceChange: (String) -> Unit,
    onAddCustomer: () -> Unit
) {
    SectionCard(
        title = "Add Customer",
        icon = Icons.Default.PersonAdd,
        description = "Enter the customer details. The balance is validated before saving."
    ) {
        InfoBox(text = "Balance must be numeric and positive (greater than 0), for example 150.75.")

        OutlinedTextField(
            value = nameInput,
            onValueChange = onNameChange,
            label = { Text("Name") },
            isError = nameError != null,
            supportingText = nameError?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = locationInput,
            onValueChange = onLocationChange,
            label = { Text("Location") },
            isError = locationError != null,
            supportingText = locationError?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = balanceInput,
            onValueChange = onBalanceChange,
            label = { Text("Balance") },
            isError = balanceError != null,
            supportingText = balanceError?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = onAddCustomer, modifier = Modifier.fillMaxWidth()) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "Add Customer")
        }
    }
}

@Composable
private fun TotalBalanceSection(
    customerCount: Int,
    totalBalance: Double?,
    onCalculateTotal: () -> Unit
) {
    SectionCard(
        title = "Total Balance",
        icon = Icons.Default.Calculate,
        description = "Adds up the balance of all customers in the selected database."
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Total customer balance",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = totalBalance?.let { formatMoney(it) } ?: "-",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$customerCount customers",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Button(onClick = onCalculateTotal, modifier = Modifier.fillMaxWidth()) {
            Icon(imageVector = Icons.Default.Calculate, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "Calculate Total Balance")
        }
    }
}

@Composable
private fun SensorSection(
    isAvailable: Boolean,
    sensorName: String,
    unit: String,
    currentValue: Float?,
    capturedValues: List<Float>,
    average: Double?,
    onCapture: () -> Unit,
    onClear: () -> Unit
) {
    SectionCard(
        title = sensorName,
        icon = Icons.Default.Sensors,
        description = "Real-time values from the device sensor. Capture values to calculate their average."
    ) {
        InfoBox(
            text = if (isAvailable) {
                "On the emulator, change the value in Extended controls > Virtual sensors."
            } else {
                "This device has no light sensor or accelerometer."
            }
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Current value (live)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = currentValue?.let { "${formatValue(it.toDouble())} $unit" } ?: "Waiting for sensor...",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onCapture,
                enabled = currentValue != null,
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = Icons.Default.TouchApp, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Capture value")
            }
            OutlinedButton(onClick = onClear) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Clear")
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Average of captured values",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = average?.let { "${formatValue(it)} $unit" } ?: "No values captured yet",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Captured (${capturedValues.size}): " +
                        capturedValues.joinToString(", ") { formatValue(it.toDouble()) },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatValue(value: Double): String = String.format(Locale.UK, "%.2f", value)

private fun formatMoney(value: Double): String = String.format(Locale.UK, "%.2f", value)
