package com.app.jetpack.screen.profile.profileInformationUpdate


import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.app.jetpack.model.ProfileUpdateModel
import com.app.jetpack.screen.profile.ProfileViewModel
import androidx.core.net.toUri
import com.app.jetpack.AuthorizedRoute
import com.app.jetpack.utils.Btn
import com.app.jetpack.utils.Topbar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileInformationUpdateScreen(
    navController : NavHostController ,
) {
    Scaffold(
        topBar = {
            Topbar(
                title = "User Information" ,
                navigationIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack ,
                        contentDescription = "Back" ,
                        modifier = Modifier
                            .padding(8.dp)
                            .clickable(onClick = {
                                navController.popBackStack()
                            })
                    )
                }
            )
        }
    ) { paddingValues ->
        ProfileInformation(
            modifier = Modifier.padding(paddingValues) , navController
        )
    }
}

//@Preview
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileInformation(
    modifier : Modifier ,
    navController : NavHostController ,
    viewModel : ProfileViewModel = hiltViewModel()
) {
    val userProfile = viewModel.profile.collectAsState().value
    val isSubmitted = remember { mutableStateOf(false) }
    val userProfileChangeState = viewModel.newProfileState.collectAsState().value
    val context = LocalContext.current

    var firstname by remember { mutableStateOf("") }
    var lastname by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var image by remember { mutableStateOf(Uri.EMPTY) }
    var dob by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    val imagePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri : Uri? ->
            if (uri != null) {
                image = uri
                Log.d("ProfileInformation" , "Selected image URI: $uri")
            } else {
                Toast.makeText(context , "No image selected" , Toast.LENGTH_SHORT).show()
            }
        }

    //validation states

    val firstnameError = (userProfileChangeState as? ProfileInformationUpdateState.ValidationError)?.firstnameError
    val lastnameError = (userProfileChangeState as? ProfileInformationUpdateState.ValidationError)?.lastnameError
    val addressError = (userProfileChangeState as? ProfileInformationUpdateState.ValidationError)?.addressError
    val phoneError = (userProfileChangeState as? ProfileInformationUpdateState.ValidationError)?.phoneError
    LaunchedEffect(key1 = userProfile , key2 = userProfileChangeState) {
        firstname = userProfile.profile?.firstName ?: ""
        lastname = userProfile.profile?.lastName ?: ""
        gender = userProfile.profile?.gender ?: ""
        email = userProfile.email ?: ""
        phone = userProfile.phone ?: ""
        image = userProfile.profile?.image?.toUri() ?: Uri.EMPTY
        dob = userProfile.profile?.dob ?: ""
        address = userProfile.profile?.address ?: ""
        viewModel.getUserProfile()
        when (userProfileChangeState) {
            is ProfileInformationUpdateState.Loading -> {
                Toast.makeText(context , "Loading..." , Toast.LENGTH_SHORT).show()
            }

            is ProfileInformationUpdateState.Success -> {
                Toast.makeText(context , "Profile Updated Successfully" , Toast.LENGTH_SHORT).show()
                navController.navigate(AuthorizedRoute.Profile.route) {
                    navController.popBackStack()
                }
            }

            is ProfileInformationUpdateState.Error -> {
                Toast.makeText(context , userProfileChangeState.errorMessage , Toast.LENGTH_SHORT)
                    .show()
            }

            else -> {}
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth() ,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = image ,
                contentDescription = "Profile Image" ,
                contentScale = ContentScale.Crop ,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .clickable {
                        imagePicker.launch("image/*")
                    }
            )
            Column {
                Text(
                    " ${userProfile.profile?.firstName} ${userProfile.profile?.lastName}" ,
                    modifier = Modifier.padding(start = 8.dp) ,
                    color = Color.Black ,
                    fontSize = 24.sp
                )
                Text(
                    userProfile.email.toString() ,
                    modifier = Modifier.padding(start = 8.dp) ,
                    color = Color.Black ,
                    fontSize = 16.sp
                )

            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp) ,
        ) {
            OutlinedTextField(
                value = firstname ,
                onValueChange = {
                    newValue ->
                    firstname = newValue
                    viewModel.onFirstnameChanged(newValue)
                } ,
                isError = firstnameError != null,
                supportingText = {
                    firstnameError?.let { Text(it) }
                },
                label = { Text("Firstname" , fontSize = 14.sp) } ,
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp) ,
                shape = RoundedCornerShape(8.dp),
            )
            OutlinedTextField(
                value = lastname ,
                onValueChange = {
                    it ->
                    lastname = it
                    viewModel.onLastnameChanged(it)
                } ,
                isError = lastnameError != null,
                supportingText = {
                    lastnameError?.let { Text(it) }
                },
                label = { Text("Lastname" , fontSize = 14.sp) } ,
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp) ,
                shape = RoundedCornerShape(8.dp) ,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            gender = genderSelected(
                gender = gender ,
                modifier = Modifier.weight(1f) ,
                onSelectedGender = { gender = it })
            dob = dobPicker(
                dob = dob ,
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
            )

        }
        OutlinedTextField(
            value = address ,
            onValueChange = {
                it ->
                address = it
                viewModel.onAddressChanged(it)
            } ,
            isError = addressError != null,
            supportingText = {
                addressError?.let { Text(it) }
            },
            label = { Text("Address") } ,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp , vertical = 8.dp) ,
            shape = RoundedCornerShape(8.dp)
        )
        OutlinedTextField(
            value = phone ,
            onValueChange = {
                it ->
                phone = it
                viewModel.onPhoneChanged(it)
            } ,
            isError = phoneError != null,
            supportingText = {
                phoneError?.let { Text(it) }
            },
            label = { Text("Phone") } ,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp , vertical = 8.dp )
                .semantics{
                    contentType = ContentType.PhoneNumber
                }
            ,
            shape = RoundedCornerShape(8.dp),
        )
        Btn(
            text = "Update Profile" ,
            buttonType = true ,
            onClick = {
                viewModel.changeUserProfile(
                    request = ProfileUpdateModel(
                        firstname = firstname ,
                        lastname = lastname ,
                        dob = dob ,
                        address = address ,
                        email = email ,
                        gender = gender ,
                        phone = phone ,
                        image = image ?: Uri.EMPTY
                    )
                )
            } ,
            modifier = Modifier
                .align(Alignment.End)
                .padding(16.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun genderSelected(
    gender : String ,
    modifier : Modifier = Modifier ,
    onSelectedGender : (String) -> Unit = {}
) : String {
    val options = listOf("Female" , "Male" , "Other")
    var expanded by remember { mutableStateOf(false) }
    var selectedOption = gender.ifEmpty { options.first() }
    ExposedDropdownMenuBox(
        expanded = expanded ,
        onExpandedChange = { expanded = ! expanded } ,
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        OutlinedTextField(
            value = selectedOption ,
            onValueChange = {} ,
            label = { Text("Gender") } ,
            modifier = modifier
                .fillMaxWidth()
                .menuAnchor() ,
            shape = RoundedCornerShape(8.dp) ,
            readOnly = true ,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            } ,
        )
        ExposedDropdownMenu(
            expanded = expanded ,
            onDismissRequest = { expanded = false } ,
            modifier = modifier.fillMaxWidth(0.5f) // Adjust width as needed
        ) {
            options.forEach { selectionOption ->
                DropdownMenuItem(
                    text = { Text(text = selectionOption) } ,
                    onClick = {
                        onSelectedGender(selectionOption)
                        selectedOption = selectionOption
                        expanded = false
                    } ,
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
    return selectedOption
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun dobPicker(
    dob : String ,
    modifier : Modifier = Modifier
) : String {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    var selectedDate = datePickerState.selectedDateMillis?.let {
        convertMillisToDate(it)
    } ?: dob
    OutlinedTextField(
        value = selectedDate ,
        onValueChange = {
            selectedDate = it
            showDatePicker = false
        } ,
        label = { Text("DOB") } ,
        readOnly = true ,
        trailingIcon = {
            IconButton(onClick = { showDatePicker = ! showDatePicker }) {
                Icon(
                    imageVector = Icons.Default.DateRange ,
                    contentDescription = "Select date"
                )
            }
        } ,
        modifier = modifier.fillMaxWidth() ,
        shape = RoundedCornerShape(8.dp)
    )

    if (showDatePicker) {
        Popup(
            onDismissRequest = { showDatePicker = false } ,
            alignment = Alignment.TopStart
        ) {
            Box(
                modifier = Modifier
                    .shadow(elevation = 4.dp)
                    .background(MaterialTheme.colorScheme.surface)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                DatePicker(
                    state = datePickerState ,
                    showModeToggle = false
                )
            }
        }
    }
    return selectedDate
}

fun convertMillisToDate(millis : Long) : String {
    val formatter = SimpleDateFormat("yyyy-MM-dd" , Locale.getDefault())
    return formatter.format(Date(millis))
}
