package com.example.myapplication.ui

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.utils.PhonePreviews

/**
 * @author runningpig66
 * @date 2026-05-10
 * @time 2:39
 *
 * 13.【视频】「无状态」、状态提升和单向数据流.mp4
 */
@Composable
fun Codelab2() {
    /* 通过 mutableStateOf 创建了状态对象，并由 remember 进行作用域内的缓存。
    需要注意的是，下方 Log.d 语句直接读取了 name.length，这在底层触发了对该状态的 get() 操作。
    根据 Compose 的依赖追踪（Dependency Tracking）机制，状态的读取位置决定了重组的作用域（Recomposition Scope）。
    由于该读取操作直接暴露在 Codelab2 函数的顶级作用域中，底层的 readObserver 会将整个 Codelab2 函数注册为该状态的观察者。
    因此，当 name 的值发生改变时，触发的失效（Invalidation）通知会导致整个 Codelab2 函数重新执行。
    在实际工程实践中，为了避免外层函数发生不必要的重组，通常建议将状态的读取操作尽可能下沉到最小的合法的可重启组（Restartable Group）中，
    例如将其置于 Button 的事件闭包或其他嵌套的 @Composable 函数内。这种状态读取下沉的模式，是精准控制局部刷新的关键手段。*/
    var name by remember { mutableStateOf("fight") }

    Log.d("Test", "当前名字长度: ${name.length}")

    Scaffold { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            var name by remember { mutableStateOf("") }
            TextField(name, onValueChange = { name = it })
        }
    }

    /*LaunchedEffect(Unit) {
        delay(3000)
        name = "Pig"
    }*/
}

@Composable
private fun ColumnFight(name: String) {
    Column(modifier = Modifier.background(Color.Red.copy(alpha = 0.1f))) {
        Text(
            text = name,
            fontSize = 24.sp
        )
    }
}

@Composable
fun showCharCount(value: String) {
    /* 此处使用了带参数的 remember(key)，其底层对应 Compose 运行时的位置记忆法（Positional Memoization）机制，
    主要用于阻断非必要的重复计算或对象分配。在函数首次执行时，尾随闭包内的计算逻辑会被执行，
    其结果将与传入的 value（即 key）一同缓存至组件树的内部结构（SlotTable）中。
    当后续由于外部驱动导致该函数发生重组时，Compose Runtime 会将新传入的 value 与缓存的旧值进行结构相等性比对（基于 equals）。
    如果比对结果判定值未发生变化，系统将直接跳过闭包的执行，复用并返回上一次缓存的结果；
    只有当入参发生实质性更改时，系统才会重新执行闭包进行计算，并更新缓存状态。这种机制在处理高开销的计算或强制依据入参刷新内部状态时尤为必要。*/
    val length = remember(value) { value.length }
    Text(text = "String length is: $length")
}

@PhonePreviews
@Composable
fun Codelab2Preview() {
    MyApplicationTheme {
        Codelab2()
    }
}
