package com.example.ucp2pam_0185.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2pam_0185.TernakKuApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(
                authRepository = ternakKuApplication().container.authRepository
            )
        }
        initializer {
            HewanListViewModel(
                hewanRepository = ternakKuApplication().container.hewanRepository
            )
        }
        initializer {
            HewanDetailViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                hewanRepository = ternakKuApplication().container.hewanRepository
            )
        }
        initializer {
            HewanFormViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                hewanRepository = ternakKuApplication().container.hewanRepository
            )
        }
    }
}

fun CreationExtras.ternakKuApplication(): TernakKuApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakKuApplication)
