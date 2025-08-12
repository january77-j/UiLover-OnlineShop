package com.example.onlineshop.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.onlineshop.model.SliderModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
/**
 * 應用程式資料存取的 Repository 類別
 *
 * 使用 Firebase Realtime Database 讀取資料，並透過 [LiveData] 對外提供可觀察的資料。
 * 目前提供載入 Banner 圖片清單的功能。
 *
 * @property firebaseDatabase Firebase Realtime Database 的單例存取點
 */
class MainRepository {
    private val fireDatabase = FirebaseDatabase.getInstance()

    /**
     * 從 Firebase 讀取「Banner」節點的資料，並以 [LiveData] 回傳。
     *
     * 此方法會註冊一個 [ValueEventListener] 長期監聽「Banner」資料節點，
     * 每當資料變更時，會即時更新並推送新的 [MutableList]<[SliderModel]> 給觀察者。
     *
     * 注意：此為長期監聽（persistent listener），呼叫端應在不再需要時移除監聽，
     * 或將其與生命週期綁定（如放在 ViewModel 中）以避免記憶體洩漏。
     *
     * @return 代表 Banner 清單的可觀察資料；資料更新時會即時推送最新內容
     * @see FirebaseDatabase.getReference
     * @see ValueEventListener
     */

    fun loadBanner(): LiveData<MutableList<SliderModel>> {
        val listData = MutableLiveData<MutableList<SliderModel>>()
        val ref = fireDatabase.getReference("Banner")

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lists = mutableListOf<SliderModel>()
                for (childSnapshot in snapshot.children) {
                    val item = childSnapshot.getValue(SliderModel::class.java)
                    item?.let { lists.add(it) }
                }
                listData.value = lists
            }

            override fun onCancelled(error: DatabaseError) {
                TODO("Not yet implemented")
            }

        })
        return listData
    }
}