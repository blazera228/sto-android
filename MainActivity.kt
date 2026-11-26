package ru.sto.orders

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("sto", MODE_PRIVATE) }
    private val orders = mutableListOf<JSONObject>()
    private lateinit var list: LinearLayout
    private fun dp(v:Int)= (v*resources.displayMetrics.density).toInt()
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState)
        try { val arr=JSONArray(prefs.getString("orders","[]")); for(i in 0 until arr.length()) orders.add(arr.getJSONObject(i)) } catch(_:Exception){}
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(16),dp(16),dp(16),dp(16)); setBackgroundColor(0xfff3f5f7.toInt()) }
        val title=TextView(this).apply { text="СТО  •  УЧЁТ ЗАКАЗОВ"; textSize=22f; setTextColor(0xff182331.toInt()); setPadding(0,0,0,dp(12)) }; root.addView(title)
        val add=Button(this).apply { text="＋  Новый заказ"; setOnClickListener { newOrder() } }; root.addView(add)
        val sc=ScrollView(this); list=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }; sc.addView(list); root.addView(sc,LinearLayout.LayoutParams(-1,0,1f)); setContentView(root); render()
    }
    private fun render(){ list.removeAllViews(); if(orders.isEmpty()){ list.addView(TextView(this).apply{text.text="\nЗаказов пока нет. Нажмите «Новый заказ».";textSize=16f;gravity=Gravity.CENTER;setPadding(dp(10),dp(24),dp(10),dp(24))});return }
        orders.reversed().forEachIndexed { index,o -> val card=LinearLayout(this).apply {orientation=LinearLayout.VERTICAL;setPadding(dp(14),dp(12),dp(14),dp(8));setBackgroundColor(-1)}
            val t=TextView(this).apply { text="${o.optString("car")}\nКлиент: ${o.optString("client")}\nЗапчасти: ${o.optString("parts")}\nРабота: ${o.optString("work")} ₽   •   Итого: ${o.optString("total")} ₽"; textSize=16f;setTextColor(0xff182331.toInt())}; card.addView(t)
            val del=Button(this).apply{text="Удалить заказ";setOnClickListener { val actual=orders.size-1-index;orders.removeAt(actual);save();render() }};card.addView(del)
            val lp=LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(12);list.addView(card,lp)
        }
    }
    private fun field(hint:String):EditText=EditText(this).apply{this.hint=hint;singleLine=true}
    private fun newOrder(){ val box=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(8),0,dp(8),0)}
        val client=field("Имя клиента"); val car=field("Автомобиль (марка, модель)");val parts=field("Запчасти: название, количество");val price=field("Стоимость запчастей (₽)");val work=field("Стоимость работы (₽)")
        listOf(client,car,parts,price,work).forEach{box.addView(it)}
        AlertDialog.Builder(this).setTitle("Новый заказ").setView(box).setNegativeButton("Отмена",null).setPositiveButton("Сохранить"){_,_->
            val p=(price.text.toString().toDoubleOrNull()?:0.0);val w=(work.text.toString().toDoubleOrNull()?:0.0);val total=p+w
            orders.add(JSONObject().put("client",client.text.toString().ifBlank{"—"}).put("car",car.text.toString().ifBlank{"Автомобиль"}).put("parts",parts.text.toString().ifBlank{"—"}).put("work",w.toString()).put("total",total.toString()));save();render()
        }.show()
    }
    private fun save(){val arr=JSONArray();orders.forEach{arr.put(it)};prefs.edit().putString("orders",arr.toString()).apply()}
}
