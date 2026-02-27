package com.lukaslechner.coroutineusecasesonandroid.usecases.coroutines.usecase8

import androidx.lifecycle.viewModelScope
import com.lukaslechner.coroutineusecasesonandroid.base.BaseViewModel
import com.lukaslechner.coroutineusecasesonandroid.mock.MockApi
import kotlinx.coroutines.launch

class RoomAndCoroutinesViewModel(
    private val api: MockApi,
    private val database: AndroidVersionDao
) : BaseViewModel<UiState>() {

    fun loadData() {
        uiState.value = UiState.Loading.LoadFromDb

        viewModelScope.launch {
            // Step 1: Fetch from the local database
            val localVersions = database.getAndroidVersions()
            if(localVersions.isEmpty()){
                uiState.value = UiState.Error(DataSource.DATABASE, "Database empty!")
            }else{
                uiState.value = UiState.Success(DataSource.DATABASE, localVersions.mapToUiModelList())
            }

            //Step 2 : Fetch from the network
            uiState.value = UiState.Loading.LoadFromNetwork
            try {
                val recentVersions = api.getRecentAndroidVersions()
                //Insert recent data into the database
                for (version in recentVersions) {
                    database.insert(version.mapToEntity())
                }
                uiState.value = UiState.Success(DataSource.NETWORK, recentVersions)
            }catch (exception: Exception){
                uiState.value = UiState.Error(DataSource.NETWORK, "Something went wrong!")
            }

        }

    }

    fun clearDatabase() {
        viewModelScope.launch {
            database.clear()
        }

    }
}

enum class DataSource(val dataSourceName: String) {
    DATABASE("Database"),
    NETWORK("Network")
}