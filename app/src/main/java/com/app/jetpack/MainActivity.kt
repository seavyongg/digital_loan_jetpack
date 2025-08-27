package com.app.jetpack

import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.app.jetpack.application.MySharePreferences
import com.app.jetpack.screen.homeScreen.HomeScreen
import com.app.jetpack.screen.requestLoan.income.IncomeScreen
import com.app.jetpack.screen.loan.LoanScreen
import com.app.jetpack.screen.loan.LoanDetailScreen
import com.app.jetpack.screen.requestLoan.loanInformation.LoanInformationScreen
import com.app.jetpack.screen.profile.ProfileScreen
import com.app.jetpack.screen.profile.changePassword.ChangePasswordScreen
import com.app.jetpack.screen.profile.profileInformationUpdate.ProfileInformationUpdateScreen
import com.app.jetpack.screen.requestLoan.RequestLoanScreen
import com.app.jetpack.screen.requestLoan.RequestLoanDetail
import com.app.jetpack.screen.signIn.SignInScreen
import com.app.jetpack.screen.signIn.SignInViewModel
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val sharePreferences: MySharePreferences = hiltViewModel<SignInViewModel>().sharePreferences
            val isLoggedIn = remember { mutableStateOf(sharePreferences.getToken() != null) }
            LaunchedEffect(navController) {
                navController.addOnDestinationChangedListener {
                    _, destination, _ ->
                    isLoggedIn.value = sharePreferences.getToken() != null
                }
            }
            AppNavigate(navController, isLoggedIn.value) {
                isLoggedIn.value = true
            }
        }
    }

    //@Preview(showBackground = true)
    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    fun AppNavigate(
        navController: NavHostController,
        isLoggedIn: Boolean,
        onLogin : () -> Unit
    ) {
        if(isLoggedIn){
            Scaffold(
                bottomBar = { BottomBar(navController) },
                modifier = Modifier.fillMaxSize()
            ) { innerPadding ->
                AppNavHost(
                    navController = navController,
                    modifier = Modifier.padding(innerPadding),
                    isLoggedIn = true
                )
            }
        }else{
            AppNavHost(
                navController = navController,
                modifier = Modifier.fillMaxSize(),
                isLoggedIn = false,
                onLogin = onLogin
            )
        }
    }

    // Bottom Navigation Bar
    @Composable
    fun BottomBar(navController: NavHostController){
        val currentDestination = navController.currentBackStackEntryAsState().value?.destination?.route
        NavigationBar(
            modifier = Modifier.fillMaxWidth(),
            windowInsets = NavigationBarDefaults.windowInsets
        ){
            Destination.entries.forEach {
                    destination -> NavigationBarItem(
                selected = currentDestination?.startsWith(destination.route) == true,
                onClick = {
                    if(currentDestination?.startsWith(destination.route) == true && currentDestination != destination.route ) {
                        // If on a detail screen, go back to the main tab screen
                        navController.navigate(destination.route) {
                            popUpTo(destination.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }else{
                        navController.navigate(destination.route) {
                            navController.popBackStack()
                        }


                    }
                },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = destination.contentDescription
                    )
                },
                label = { Text(destination.label)}
            )
            }
        }
    }
    // Navigation Host
    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    fun AppNavHost(
        navController: NavHostController,
        modifier: Modifier = Modifier,
        isLoggedIn: Boolean,
        onLogin: () -> Unit = {}
    ) {
        NavHost(
            navController = navController,
            startDestination =  if (isLoggedIn) {
                "authorized"
            } else {
                "unauthorized"
            },
            modifier = modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            authorizedGraph(navController)
            unauthorizedGraph(navController, onLogin)
        }
    }

    fun NavGraphBuilder.unauthorizedGraph(
        navController: NavHostController,
        onLogin: () -> Unit
    ) {
        navigation(
            startDestination = UnauthorizedRoute.SignIn.route,
            route = "unauthorized"
        ) {
            composable(UnauthorizedRoute.SignIn.route) {
                SignInScreen(
                    onSignInSuccess = {
                        onLogin()  // update the login state
                        navController.navigate("authorized") {
                            popUpTo(navController.graph.startDestinationId) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(UnauthorizedRoute.SignUp.route) {
                // SignUpScreen(navController)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun NavGraphBuilder.authorizedGraph(
        navController: NavHostController,
    ) {
        navigation(
            startDestination = AuthorizedRoute.Home.route,
            route = "authorized"
        ) {
            composable(Destination.HOME.route) {
                HomeScreen(navController)
            }
            composable(Destination.LOAN.route) {
                LoanScreen(navController)
            }
            composable(Destination.REQUESTLOAN.route) {
                RequestLoanScreen(navController)
            }
            composable(Destination.PROFILE.route) {
                ProfileScreen(navController)
            }
            composable(AuthorizedRoute.Income.route ){
                IncomeScreen( navController)
            }
            composable(AuthorizedRoute.LoanInfo.route) {
                LoanInformationScreen(navController = navController)
            }

            composable(AuthorizedRoute.profileUpdate.route ) {
                ProfileInformationUpdateScreen(navController)
            }
            composable(AuthorizedRoute.PasswordUpdate.route) {
                ChangePasswordScreen(navController)
            }
            composable(AuthorizedRoute.RequestLoan.route + "/{LOAN_ID}"
                    + "/{LOAN_AMOUNT}"
                    + "/{LOAN_DURATION}"
                    + "/{LOAN_REQUEST_DATE}"
                    + "/{LOAN_TYPE}"
                    + "/{LOAN_STATUS}"
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("LOAN_ID")
                val amount = backStackEntry.arguments?.getString("LOAN_AMOUNT")
                val duration = backStackEntry.arguments?.getString("LOAN_DURATION")
                val requestDate = backStackEntry.arguments?.getString("LOAN_REQUEST_DATE")
                val loanType = backStackEntry.arguments?.getString("LOAN_TYPE")
                val status = backStackEntry.arguments?.getString("LOAN_STATUS")
                Log.d("RequestLoanDetail", "ID: $id, Amount: $amount, Duration: $duration, RequestDate: $requestDate, LoanType: $loanType, Status: $status")
                RequestLoanDetail(
                    amount = amount ?: "",
                    duration = duration ?: "",
                    requestDate = requestDate ?: "",
                    loanType = loanType ?: "",
                    status = status ?: "",
                    onBackClick = { navController.navigateUp() }
                )
            }
            composable(Destination.LOAN.route + "/{loanId}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("loanId")
                Log.d("RequestLoanDetail", "ID: $id")
                LoanDetailScreen(
                    id = id ?: "",
                    onClicked = { navController.navigateUp() }
                )
            }
        }
    }

    enum class Destination(
        val route: String ,
        val label: String,
        val icon: ImageVector,
        val contentDescription: String
    ) {

        HOME(
            label = "Home",
            route = AuthorizedRoute.Home.route,
            icon = Icons.Default.Home,
            contentDescription = "Home Screen"
        ),
        REQUESTLOAN(
            route = AuthorizedRoute.RequestLoan.route,
            label = "Request Loan",
            icon = Icons.Default.Info, // Replace with actual icon
            contentDescription = "Request Loan Screen"
        ),
        LOAN(
            route = AuthorizedRoute.Loan.route,
            label = "Loan",
            icon = Icons.Default.Menu, // Replace with actual icon
            contentDescription = "Loan Screen"
        ),
        PROFILE(
            route = AuthorizedRoute.Profile.route,
            label = "Profile",
            icon = Icons.Default.Person,
            contentDescription = "Profile Screen"
        )

    }

}
sealed class AuthorizedRoute(val route: String, val id: String? = null) {

    data object Home : AuthorizedRoute(route = "Home")

    data object Loan : AuthorizedRoute(route = "Loan")

    data object RequestLoan : AuthorizedRoute(route = "RequestLoan")

    data object RequestLoanDetails : AuthorizedRoute(route = "RequestLoanDetails", id = "id")

    data object LoanDetails : AuthorizedRoute(route = "LoanDetails", id = "id")

    data object Income : AuthorizedRoute(route = "Home/Income")

    data object LoanInfo : AuthorizedRoute(route = "Home/LoanInfo")
    data object profileUpdate : AuthorizedRoute(route = "ProfileUpdate")

    data object PasswordUpdate : AuthorizedRoute(route = "Profile/PasswordUpdate")
    data object Profile : AuthorizedRoute(route = "Profile")
}

sealed class UnauthorizedRoute(val route: String, val id: String? = null) {

    data object SignIn : UnauthorizedRoute(route = "SignIn")

    data object SignUp : UnauthorizedRoute(route = "SignUp")


    data object ForgotPassword : UnauthorizedRoute(route = "ForgotPassword")

}

