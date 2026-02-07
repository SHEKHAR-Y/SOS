package com.example.sos.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.sos.R
import com.example.sos.data.offline.Table3
import com.example.sos.viewModel.RoomViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsertEmergencyContactScreen(
    onClickBack: () -> Unit,
    roomViewModel: RoomViewModel = hiltViewModel()
) {
    // current emergency contacts
    val emergencyContacts by roomViewModel.emergencyContacts.collectAsState()
    println(emergencyContacts) // testing
    val emergencyContactInserted by roomViewModel.emergencyContactInserted.collectAsState()

    // information states
    var name by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }

    // error states
    var nameError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }

    // focus register
    val nameFocusRequester = remember { FocusRequester() }
    val phoneNumberFocusRequester = remember { FocusRequester() }

    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        nameFocusRequester.requestFocus()
    }

    LaunchedEffect(emergencyContactInserted) {
        println("flag triggered : $emergencyContactInserted")
        if (emergencyContactInserted != null && emergencyContactInserted!! > 0L) {
            // means contact inserted successfully
            println(emergencyContactInserted) // testing
            name = ""
            phoneNumber = ""
            roomViewModel.resetEmergencyContactInserted()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Emergency Contact",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            onClickBack()
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.left_arrow),
                            null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    bottom = 30.dp,
                    start = 20.dp,
                    end = 20.dp
                )
                .navigationBarsPadding()
        ) {
            // instructions
            item {
                Text(
                    "Add Emergency Contact",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Choose someone you trust and who can respond quickly. This person will be notified when you need help, so pick someone who is usually reachable and aware of your situation.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Light
                    )
                )
                Spacer(Modifier.height(20.dp))
            }
            // add emergency contact
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0x65E3E3E3)
                    ),
                    shape = RoundedCornerShape(0)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                nameError = false
                            },
                            modifier = Modifier
                                .focusRequester(nameFocusRequester)
                                .border(
                                    2.dp,
                                    if (nameError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
                                    RoundedCornerShape(20)
                                )
                                .fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = {
                                    phoneNumberFocusRequester.requestFocus()
                                }
                            ),
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            shape = RoundedCornerShape(20),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onBackground
                            ),
                            placeholder = {
                                Text(
                                    "Name",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                )
                            }
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = {
                                phoneNumber = it
                                phoneError = false
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                }
                            ),
                            modifier = Modifier
                                .focusRequester(phoneNumberFocusRequester)
                                .border(
                                    2.dp,
                                    if (phoneError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
                                    RoundedCornerShape(20)
                                )
                                .fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            shape = RoundedCornerShape(20),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onBackground
                            ),
                            placeholder = {
                                Text(
                                    "Phone number excluding (+91)",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                )
                            }
                        )
                        Spacer(Modifier.height(20.dp))
                        Text(
                            buildAnnotatedString {
                                append("Make sure all the ")
                                withStyle(
                                    style = SpanStyle(fontWeight = FontWeight.SemiBold)
                                ) {
                                    append("Information")
                                }
                                append(" you've entered is ")
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.SemiBold
                                    )
                                ) {
                                    append("Correct.")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Light,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier
                                .padding(bottom = 5.dp)
                        )
                        Button(
                            onClick = {
                                nameError = name.isEmpty()
                                phoneError = phoneNumber.length != 10
                                if (name.isEmpty() || phoneNumber.length != 10) {
                                    return@Button
                                }
                                roomViewModel.insertEmergencyContact(name, phoneNumber)

                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(20),
                            colors = ButtonDefaults.buttonColors(
                                contentColor = MaterialTheme.colorScheme.onBackground,
                                containerColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text(
                                "Add",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            )
                        }

                    }
                }
                Spacer(Modifier.height(20.dp))
            }
            // contact list
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0x65E3E3E3)
                    ),
                    shape = RoundedCornerShape(0),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "Your Emergency Contacts",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(Modifier.height(20.dp))
                        if (emergencyContacts.isNullOrEmpty()) {
                            Text(
                                "No Emergency Contact Found",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                        emergencyContacts?.let { item ->
                            item.forEach {
                                EmergencyContactItem(
                                    id = it.id,
                                    name = it.name,
                                    phoneNumber = it.phoneNumber,
                                    onClickRemove = {
                                        roomViewModel.removeEmergencyContact(it)
                                    }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }

        Column(
            modifier = Modifier
                .padding(
                    horizontal = 20.dp,
                    vertical = 10.dp
                )
                .navigationBarsPadding()
                .fillMaxSize(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        )
        {
            Text(
                buildAnnotatedString {
                    append("\nYour")
                    withStyle(
                        style = SpanStyle(fontWeight = FontWeight.SemiBold)
                    ) {
                        append(" location ")
                    }
                    append("is shared via")
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.SemiBold
                        )
                    ) {
                        append(" message ")
                    }
                    append("with all")
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.SemiBold
                        )
                    ) {
                        append(" emergency contacts ")
                    }
                    append("when an emergency is activated.")
                },
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Light
                ),
                modifier = Modifier
                    .padding(top = 20.dp)
                    .background(MaterialTheme.colorScheme.background)
            )
        }
    }
}

@Composable
fun EmergencyContactItem(
    id: Int,
    name: String,
    phoneNumber: String,
    onClickRemove: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                name,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(Modifier.height(5.dp))
            Text(
                phoneNumber,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
        Spacer(Modifier.weight(1f))
        TextButton(
            onClick = {
                onClickRemove(id)
            }
        ) {
            Text(
                "Remove",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error
                )
            )
        }
    }
}