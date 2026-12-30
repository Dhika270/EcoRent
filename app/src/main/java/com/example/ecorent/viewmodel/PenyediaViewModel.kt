package com.example.ecorent.viewmodel.provider

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ecorent.repositori.AplikasiEcoRent
import com.example.ecorent.viewmodel.AnggotaViewModel
import com.example.ecorent.viewmodel.BookingViewModel
import com.example.ecorent.viewmodel.DetailViewModel
import com.example.ecorent.viewmodel.DetailBookingViewModel
import com.example.ecorent.viewmodel.EditViewModel
import com.example.ecorent.viewmodel.EntryViewModel
import com.example.ecorent.viewmodel.EntryBookingViewModel
import com.example.ecorent.viewmodel.FormUlasanViewModel
import com.example.ecorent.viewmodel.HomeViewModel
import com.example.ecorent.viewmodel.KategoriViewModel
import com.example.ecorent.viewmodel.LoginViewModel
import com.example.ecorent.viewmodel.ProfilViewModel
import com.example.ecorent.viewmodel.RegisterViewModel
import com.example.ecorent.viewmodel.UlasanViewModel

fun CreationExtras.aplikasiEcoRent(): AplikasiEcoRent =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiEcoRent

private val CreationExtras.wadah get() = aplikasiEcoRent().container

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { LoginViewModel(wadah.repositoryAuth) }
        initializer { RegisterViewModel(wadah.repositoryAuth) }
        initializer { HomeViewModel(wadah.repositoryAlat) }
        initializer { DetailViewModel(createSavedStateHandle(), wadah.repositoryAlat) }
        initializer { EntryViewModel(wadah.repositoryAlat, wadah.penyimpananLokal) }
        initializer { EditViewModel(createSavedStateHandle(), wadah.repositoryAlat, wadah.penyimpananLokal) }
        initializer { KategoriViewModel(wadah.repositoryAlat) }
        initializer { BookingViewModel(wadah.repositoryBooking) }
        initializer {
            EntryBookingViewModel(createSavedStateHandle(), wadah.repositoryAlat, wadah.repositoryBooking)
        }
        initializer {
            DetailBookingViewModel(createSavedStateHandle(), wadah.repositoryBooking, wadah.penyimpananLokal)
        }
        initializer { UlasanViewModel(wadah.repositoryUlasan) }
        initializer { FormUlasanViewModel(createSavedStateHandle(), wadah.repositoryUlasan) }
        initializer {
            ProfilViewModel(wadah.repositoryPengguna, wadah.repositoryAuth, wadah.penyimpananLokal)
        }
        initializer { AnggotaViewModel(wadah.repositoryPengguna, wadah.penyimpananLokal) }
    }
}
