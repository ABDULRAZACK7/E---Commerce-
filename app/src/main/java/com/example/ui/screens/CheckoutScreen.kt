package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SecurityGuaranteeBadge
import com.example.ui.theme.SecurityGreen
import com.example.ui.viewmodel.MarketViewModel
import com.example.ui.viewmodel.PaymentProcessingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: MarketViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val subtotal by viewModel.cartSubtotal.collectAsState()
    val isPromoApplied by viewModel.isPromoApplied.collectAsState()
    val paymentState by viewModel.paymentState.collectAsState()

    // Shipping state
    val name by viewModel.shippingName.collectAsState()
    val address by viewModel.shippingAddress.collectAsState()
    val city by viewModel.shippingCity.collectAsState()
    val state by viewModel.shippingState.collectAsState()
    val zip by viewModel.shippingZip.collectAsState()

    // Card state
    val cardHolder by viewModel.cardHolderName.collectAsState()
    val cardNumber by viewModel.cardNumber.collectAsState()
    val expiry by viewModel.cardExpiry.collectAsState()
    val cvv by viewModel.cardCvv.collectAsState()
    val useWallet by viewModel.useExpressWallet.collectAsState()
    val requireBiometrics by viewModel.requireBiometrics.collectAsState()

    var shippingMethodIndex by remember { mutableStateOf(0) } // 0 = Standard, 1 = Express
    val shippingFee = if (shippingMethodIndex == 0) 4.99 else 12.99
    val discount = if (isPromoApplied) subtotal * 0.10 else 0.0
    val finalTotal = (subtotal - discount + shippingFee).coerceAtLeast(0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Secure Payment Gateway", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = { viewModel.processPaymentAndCheckout() },
                        enabled = paymentState !is PaymentProcessingState.Processing && (useWallet || (cardNumber.isNotBlank() && cvv.isNotBlank())),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pay $${String.format("%.2f", finalTotal)} Securely",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Security Header Banner
            item {
                SecurityGuaranteeBadge()
            }

            // Shipping Address Card
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "1. Shipping Address", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = name,
                            onValueChange = { viewModel.shippingName.value = it },
                            label = { Text("Full Recipient Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = address,
                            onValueChange = { viewModel.shippingAddress.value = it },
                            label = { Text("Street Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = city,
                                onValueChange = { viewModel.shippingCity.value = it },
                                label = { Text("City") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = state,
                                onValueChange = { viewModel.shippingState.value = it },
                                label = { Text("State") },
                                singleLine = true,
                                modifier = Modifier.width(80.dp)
                            )
                            OutlinedTextField(
                                value = zip,
                                onValueChange = { viewModel.shippingZip.value = it },
                                label = { Text("Zip") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(90.dp)
                            )
                        }
                    }
                }
            }

            // Shipping Method Card
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "2. Select Delivery Method", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (shippingMethodIndex == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { shippingMethodIndex = 0 }
                                .padding(12.dp)
                        ) {
                            RadioButton(
                                selected = shippingMethodIndex == 0,
                                onClick = { shippingMethodIndex = 0 }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Eco Carbon-Neutral Delivery", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = "Recycled packaging • 3-5 Business Days", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(text = "$4.99", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (shippingMethodIndex == 1) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { shippingMethodIndex = 1 }
                                .padding(12.dp)
                        ) {
                            RadioButton(
                                selected = shippingMethodIndex == 1,
                                onClick = { shippingMethodIndex = 1 }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Express Studio Priority Delivery", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = "Direct from Artisan Workshop • 1-2 Days", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(text = "$12.99", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            // Secure Payment Gateway Section
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CreditCard, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "3. Payment Details", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "256-BIT SSL",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Toggle between Card vs Google Pay Wallet
                        TabRow(
                            selectedTabIndex = if (useWallet) 1 else 0,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            indicator = {}
                        ) {
                            Tab(
                                selected = !useWallet,
                                onClick = { viewModel.useExpressWallet.value = false },
                                text = { Text("Credit / Debit Card", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            )
                            Tab(
                                selected = useWallet,
                                onClick = { viewModel.useExpressWallet.value = true },
                                text = { Text("Google Pay Wallet", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (useWallet) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                    .padding(20.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Filled.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Google Pay Express Checkout Enabled",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "One-touch payment authorized via biometric device security",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            // Card details form
                            OutlinedTextField(
                                value = cardHolder,
                                onValueChange = { viewModel.cardHolderName.value = it },
                                label = { Text("Cardholder Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = cardNumber,
                                onValueChange = { viewModel.cardNumber.value = it },
                                label = { Text("Card Number (16 Digits)") },
                                leadingIcon = { Icon(Icons.Filled.CreditCard, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = expiry,
                                    onValueChange = { viewModel.cardExpiry.value = it },
                                    label = { Text("Expiry MM/YY") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = cvv,
                                    onValueChange = { viewModel.cardCvv.value = it },
                                    label = { Text("CVV Code") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    visualTransformation = PasswordVisualTransformation(),
                                    modifier = Modifier.width(110.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Switch(
                                checked = requireBiometrics,
                                onCheckedChange = { viewModel.requireBiometrics.value = it }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = "Biometric / PIN Verification", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Text(text = "Prompt device fingerprint/passcode before processing", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Summary Breakdown
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Order Total Breakdown", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        SummaryRow(label = "Goods Subtotal (${cartItems.sumOf { it.quantity }} items)", amount = subtotal)
                        SummaryRow(label = "Selected Delivery", amount = shippingFee)
                        if (isPromoApplied) {
                            SummaryRow(label = "Promo HANDMADE10 (10% Off)", amount = -discount, isDiscount = true)
                        }

                        Divider(modifier = Modifier.padding(vertical = 8.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Final Total Charged", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                text = "$${String.format("%.2f", finalTotal)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    // Payment Processing Overlay Modal
    if (paymentState is PaymentProcessingState.Processing) {
        val state = paymentState as PaymentProcessingState.Processing
        AlertDialog(
            onDismissRequest = {},
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = SecurityGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Secure Gateway Processing", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier.size(56.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = state.stepText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Encrypted 256-Bit SSL Handshake Active",
                        fontSize = 10.sp,
                        color = SecurityGreen,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            },
            confirmButton = {}
        )
    }
}
