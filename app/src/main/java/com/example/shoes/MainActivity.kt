package com.example.shoes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

import androidx.navigation.compose.rememberNavController
import com.example.shoes.ui.theme.ShoesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ShoesTheme {

                val userViewModel: UserViewModel = viewModel()

                AppNavHost(userViewModel = userViewModel)
            }
        }
    }
}

enum class UserRole {
    GUEST, CLIENT, MANAGER, ADMIN
}

data class User(
    val login: String,
    val password: String,
    val role: UserRole
)

object FakeUsers {
    val users = listOf(
        User("client", "1234", UserRole.CLIENT),
        User("manager", "1234", UserRole.MANAGER),
        User("admin", "1234", UserRole.ADMIN)
    )
}

data class Shoe(
    val id: Int,
    val name: String,
    val price: Int,
    val size: Int,
    val brand: String
)

object FakeShoesRepository {

    val shoes = mutableListOf(
        Shoe(1, "Nike Air", 8500, 42, "Nike"),
        Shoe(2, "Adidas Run", 7800, 41, "Adidas"),
        Shoe(3, "Puma Street", 6900, 43, "Puma")
    )
}

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Products : Screen("products")
    object Orders : Screen("orders")
    object EditProduct : Screen("edit_product")
}

@Composable
fun AppNavHost(userViewModel: UserViewModel) {
    val navController = rememberNavController()

    NavHost(navController, startDestination = Screen.Login.route) {

        composable(Screen.Login.route) {
            LoginScreen(navController, userViewModel)
        }

        composable(Screen.Products.route) {
            ProductsScreen(userViewModel)
        }

        composable(Screen.Orders.route) {
            OrdersScreen()
        }
    }
}

class UserViewModel : ViewModel() {

    var currentRole by mutableStateOf(UserRole.GUEST)
        private set

    fun login(login: String, password: String): Boolean {
        val user = FakeUsers.users.find {
            it.login == login && it.password == password
        }
        return if (user != null) {
            currentRole = user.role
            true
        } else false
    }

    fun loginAsGuest() {
        currentRole = UserRole.GUEST
    }
}

@Composable
fun LoginScreen(
    navController: NavController,
    userViewModel: UserViewModel
) {
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text("ООО «Обувь»", fontSize = 24.sp)

        OutlinedTextField(
            value = login,
            onValueChange = { login = it },
            label = { Text("Логин") }
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") }
        )

        Button(onClick = {
            if (userViewModel.login(login, password)) {
                navController.navigate(Screen.Products.route)
            } else error = true
        }) {
            Text("Войти")
        }

        Button(onClick = {
            userViewModel.loginAsGuest()
            navController.navigate(Screen.Products.route)
        }) {
            Text("Войти как гость")
        }

        if (error) {
            Text("Неверный логин или пароль", color = Color.Red)
        }
    }
}

@Composable
fun ProductsScreen(userViewModel: UserViewModel) {

    val shoes = FakeShoesRepository.shoes
    val role = userViewModel.currentRole

    Column(modifier = Modifier.padding(16.dp)) {

        Text("Каталог обуви", fontSize = 22.sp)

        if (role == UserRole.MANAGER || role == UserRole.ADMIN) {
            Text("Доступны поиск, сортировка и фильтрация")
        }

        LazyColumn {
            items(shoes) { shoe ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(shoe.name)
                        Text("Бренд: ${shoe.brand}")
                        Text("Размер: ${shoe.size}")
                        Text("Цена: ${shoe.price} ₽")

                        if (role == UserRole.ADMIN) {
                            Button(onClick = { /* редактирование */ }) {
                                Text("Редактировать")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrdersScreen() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Заказы", fontSize = 22.sp)
        Text("Список заказов (фейковые данные)")
    }
}
