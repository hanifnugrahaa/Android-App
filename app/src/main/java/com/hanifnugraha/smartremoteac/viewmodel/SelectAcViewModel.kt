package com.hanifnugraha.smartremoteac.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

// Data untuk daftar merek AC
private val allAcBrands = listOf(
    "3M", "Aidelong", "Airwell", "Aite", "Akira", "Altus", "Amico", "Alpin", "Aucma", "Aux",
    "Aoke", "Aoli", "Apollo", "Armstrong", "Ballu", "Banshen", "Beko", "Big-Thumb", "Blue Star",
    "Boerka", "Bosch", "Briel", "Carrier", "Changhong", "Chigo", "Chunlan", "Conrowa", "Consul",
    "Corona", "Crown", "Daikin", "Daewoo", "Delonghi", "Doctor", "Dongbao", "Dongxinbao",
    "Ecovacs", "EWT", "Elexrolux", "Fedders", "Feiedrich", "Feige", "Feilu", "Ferroli", "First",
    "Frestech", "Fujitsu", "Funai", "Galanz", "GE", "Glee", "Goldstar", "Gree", "Guangda",
    "Guqiao", "Haier", "Helton", "Hemilton", "Hicon", "Hisense", "Hitachi", "Hongyi", "Huabao",
    "Huagao", "Huake", "Hualing", "Huamei", "Huanghe", "Huifeng", "Hyundai", "Inycin", "JDC",
    "Jiangnan", "Jiale", "JMstar", "Jinda", "Jinsong", "Johnso", "Kangli", "Kelong", "Kenwood",
    "Klimatair", "Konka", "Lennox", "LG", "Liangyu", "Likeair", "Littleswan", "Longhe", "Loren-Sebo",
    "Mcquay", "Midea", "Mitsubishi", "Mitsuka", "National", "NEC", "Nikko", "Niso", "Noritz",
    "Olimpia Splendid", "Oulu", "Panasonic", "Panda", "Penguin", "Philco", "Proton", "Raybo", "Rheem",
    "Rhoss", "Rijiang", "Rork", "Rowa", "Sabro", "Saijo Denki", "Sampo", "Samsung", "Sanyo", "Sasuki",
    "Shangling", "Sharp", "Shengfeng", "Shinco", "Shuanglu", "Shuai", "Kang", "Sogo", "Songxing",
    "Sova", "Suntec", "Tadiair", "Tadiran", "Tatung", "TCL", "Teco", "Tianjin", "Tianyuan", "Toboom",
    "Tokyo", "Toshiba", "Toyo", "Trane", "Uni-air", "Uttleduck", "Vaillant", "Vatti", "Voltas",
    "Vortex", "Weili", "Weiteli", "Whirlpool", "White-Westinghouse", "Widetec", "Xileng", "Xinghe",
    "Xinle", "Yangzi", "Yair", "Yaoma", "Yinyan", "York", "Zanussi", "Zhen Bao", "Zomix", "Zoomix"
)

data class SelectAcUiState(
    val searchQuery: String = "",
    val popularBrands: List<String> = allAcBrands.take(12)
)

@HiltViewModel
class SelectAcViewModel @Inject constructor() : ViewModel() {
    // State untuk menampung query pencarian
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    // State untuk menampung daftar merek
    private val _allBrands = MutableStateFlow(allAcBrands)

    // StateFlow yang secara otomatis memfilter daftar merek
    val filteredBrands: StateFlow<List<String>> = _searchQuery
        .combine(_allBrands) { query, brands ->
            if (query.isBlank()) {
                brands
            } else {
                brands.filter {
                    it.contains(query, ignoreCase = true)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = _allBrands.value
        )

    //  UI State untuk popularBrands
    private val _uiState = MutableStateFlow(SelectAcUiState())
    val uiState = _uiState.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }
}