package com.app.jetpack.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.navOptions
import com.app.jetpack.AuthorizedRoute
import coil.compose.AsyncImage
import com.app.jetpack.screen.signIn.SignInViewModel
import com.app.jetpack.utils.AlertDialogRequest
import com.app.jetpack.utils.Topbar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavHostController
) {
    Surface {
        Scaffold(
            topBar = {
                Topbar(
                    title = "Profile Information"
                )
            },
            content = {
                Column (
                    modifier = Modifier.padding(it)
                ){
                    CardUserProfile(navController)
                    Spacer(
                        modifier = Modifier.padding(16.dp)
                    )
                    MoreDetail(navController)
                }
            }
        )
    }
}

@Composable
fun MoreDetail(
    navController: NavController,
    logoutViewModel: SignInViewModel = hiltViewModel()
){
    val openAlertDialog = remember { mutableStateOf(false) }
    Column (
        modifier = Modifier.fillMaxWidth()
    ){
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = Color.LightGray
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(8.dp)
                .clickable(
                    onClick = {
                        navController.navigate(AuthorizedRoute.profileUpdate.route)
                    }
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            Text("Your Information Detail")
            Icon( imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Go" , modifier = Modifier.size(24.dp))
        }
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = Color.LightGray
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(8.dp)
                .clickable(
                    onClick = {
                        navController.navigate(AuthorizedRoute.PasswordUpdate.route)
                    }
                    )
            ,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            Text("Update Password")
            Icon( imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Go", modifier = Modifier.size(24.dp) )
        }
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = Color.LightGray
        )
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            Text("Privacy Policy")
            Icon( imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Go", modifier = Modifier.size(24.dp) )
        }
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = Color.LightGray
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(8.dp)
            ,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ){
            Text("Terms and Conditions")
            Icon( imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Go", modifier = Modifier.size(24.dp))
        }
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = Color.LightGray
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(8.dp)
                .clickable(
                    onClick = {
                        openAlertDialog.value = true
                    }
                )
            ,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ){
            Text("Logout")
            Icon( imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Go", modifier = Modifier.size(24.dp))
        }
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = Color.LightGray
        )
    }
    if(openAlertDialog.value){
        AlertDialogRequest(
            onDismissRequest = { openAlertDialog.value = false },
            onConfirmation = {
                logoutViewModel.logout()
                navController.navigate("unauthorized"){
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            } ,
            dialogTitle = "Logout",
            dialogText = "Are you sure you want to logout?",
            icon = Icons.Rounded.Info,
        )
    }
}

@Composable
fun CardUserProfile(
    navController: NavHostController,
    viewModel: ProfileViewModel = hiltViewModel()
){
    val userProfile = viewModel.profile.collectAsState().value
    LaunchedEffect(key1 = userProfile) {
        viewModel.getUserProfile()
    }
    if (viewModel.loading.collectAsState().value){
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Loading...", color = Color.Gray, fontSize = 20.sp)
        }
    }
        Row(
            modifier = Modifier.padding(8.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ){
            AsyncImage(
                model = userProfile.profile?.image,
                contentDescription = "Profile Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(100.dp).clip(RoundedCornerShape(50.dp))
            )
            Column {
                Text(userProfile.profile?.firstName.toString() + " " + userProfile.profile?.lastName.toString(),
                    modifier = Modifier.padding(start = 8.dp),
                    color = Color.Black,
                    fontSize = 24.sp
                )
                Text(userProfile.email.toString(),
                    modifier = Modifier.padding(start = 8.dp),
                    color = Color.Black,
                    fontSize = 16.sp
                )

            }
        }
}