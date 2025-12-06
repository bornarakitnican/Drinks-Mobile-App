package com.example.piceapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.piceapp.CategoriesScreen
import com.example.piceapp.model.CategoryType
import com.example.piceapp.ui.theme.PiceTheme

@ExperimentalMaterial3Api

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PiceTheme {
                val nav = rememberNavController()
                NavHost(navController = nav, startDestination = "categories") {

                    composable("categories") {
                        CategoriesScreen(
                            onOpenCategory = { cat: CategoryType ->
                                nav.navigate("drinks/${cat.name}") // npr. drinks/SOKOVI
                            }
                        )
                    }

                    composable("drinks/{cat}") { backStackEntry ->
                        val catArg = backStackEntry.arguments?.getString("cat") ?: "SOKOVI"
                        val category = CategoryType.valueOf(catArg)
                        DrinksScreen(category = category, onBack = { nav.popBackStack() })
                    }

                }
            }
        }
    }
}
