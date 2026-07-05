package com.justdeax.composeclock.util

//import androidx.activity.ComponentActivity
//import androidx.activity.viewModels
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.ViewModelProvider
//
//inline fun <reified VM : ViewModel> ComponentActivity.viewModelsFactory(
//    crossinline creator: () -> VM
//) = viewModels<VM> {
//    object : ViewModelProvider.Factory {
//        override fun <T : ViewModel> create(modelClass: Class<T>): T {
//            @Suppress("UNCHECKED_CAST")
//            return creator() as T
//        }
//    }
//}