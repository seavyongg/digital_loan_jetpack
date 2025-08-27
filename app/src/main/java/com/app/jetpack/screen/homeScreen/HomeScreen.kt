package com.app.jetpack.screen.homeScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.app.jetpack.AuthorizedRoute
import com.app.jetpack.R
import com.app.jetpack.utils.Btn
import com.app.jetpack.utils.Topbar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = if (isSystemInDarkTheme()) Color.Black else Color.White
    ) {
        Scaffold(
            topBar = {
                Topbar(
                    title = "JorngKa",
                )
            },
            content = {
                Column(
                    modifier = Modifier.padding(it)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_home),
                        contentDescription = "Home Image",
                        modifier = Modifier.fillMaxWidth().height(300.dp)
                    )
                    Text(
                        text = "Welcome to Jorng Ka",
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 16.dp),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "1.Tell us about yourself",
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        fontSize = 16.sp,
                    )
                    Text(
                        text = "2.ID check",
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        fontSize = 16.sp,
                    )
                    Text(
                        text = "3.Submit your bank account",
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        fontSize = 16.sp,
                    )
                    Text(
                        text = "4.Collect your money",
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        fontSize = 16.sp,
                    )
                    Text(
                        text = "5.Repay on time",
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        fontSize = 16.sp,
                    )
                    Btn(
                        onClick = {
                            navigationRoute(navController)
                        },
                        text = "Start to Request Loan",
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        buttonType = true
                    )
                }
            }
        )
    }
}
fun navigationRoute(navController: NavHostController) {
    navController.navigate(AuthorizedRoute.Income.route)

}