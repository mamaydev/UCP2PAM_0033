package com.mamay.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mamay.ternakku.TernakKuApp

fun CreationExtras.aplikasiTernak(): TernakKuApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakKuApp

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val aplikasi = aplikasiTernak()
            AuthViewModel(
                repositoryAuth = aplikasi.container.repositoryAuth,
                sesiRepository = aplikasi.container.sesiRepository
            )
        }
        initializer {
            DaftarViewModel(aplikasiTernak().container.repositoryAuth)
        }
        initializer {
            HomeViewModel(aplikasiTernak().container.repositoryHewan)
        }
        initializer {
            DetailViewModel(
                savedStateHandle = createSavedStateHandle(),
                repositoryHewan = aplikasiTernak().container.repositoryHewan
            )
        }
        initializer {
            EntryViewModel(aplikasiTernak().container.repositoryHewan)
        }
        initializer {
            EditViewModel(
                savedStateHandle = createSavedStateHandle(),
                repositoryHewan = aplikasiTernak().container.repositoryHewan
            )
        }
    }
}
