package com.example.myapplication.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.utils.PhonePreviews

/**
 * @author runningpig66
 * @date 2026-05-18
 * @time 0:37
 *
 * 14.【视频】更新-List-竟然不会触发刷新？——状态机制的背后.mp4
 */
@SuppressLint("UnrememberedMutableState")
@Composable
fun Codelab3() {
    var flag by mutableStateOf(1)
    /* 在 Compose 的状态追踪机制中，基础的 mutableStateOf 默认仅依赖对象引用的变更来触发重组。
    对于标准库中的 MutableList 或 MutableMap，当我们对其执行 add() 或 put() 等修改内部元素的操作时，集合对象本身的内存地址并未发生改变。
    因此，底层的 writeObserver 无法感知到这种内部结构的数据突变，进而导致依赖该集合的 UI 无法发生重组刷新。
    * 为处理这种结构化数据的变更，Compose 提供了底层的响应式集合 API：mutableStateListOf 和 mutableStateMapOf。
    它们返回的实例（SnapshotStateList / SnapshotStateMap）深度集成了 Compose 的快照系统。
    当开发者对其进行元素的增删改时，这些专属集合类会在内部主动拦截修改操作，并向底层的状态系统上报变更通知，
    从而准确触发依赖了该集合中相关数据的局部可重启组（Restartable Group）进行重新执行。这是在 Compose 工程中处理动态列表与映射数据的标准规范。*/
    val nums = mutableStateListOf(1, 2, 3)
    val map = mutableStateMapOf(1 to "One", 2 to "Two")

    Scaffold { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                /*Text(
                    text = flag.toString(),
                    fontSize = 24.sp,
                    modifier = Modifier
                        .clickable { flag++ }
                        .background(Color.Gray)
                        .padding(8.dp)
                )*/
                Button(onClick = {
                    val mapSize = map.size.inc()
                    map[mapSize] = mapSize.toString()

                    // nums.add(nums.last().inc())
                    /*nums = nums.toMutableList().apply {
                        add(last().inc())
                    }*/
                }) {
                    Text("add 1")
                }
                /*for (num in nums) {
                    Text("第 $num 块文字")
                }*/
                for ((key, value) in map) {
                    Text(text = "$key : $value")
                }
            }
        }
    }

    /*LaunchedEffect(Unit) {
        delay(3000)
        name = "Pig"
    }*/
}

@PhonePreviews
@Composable
fun Codelab3Preview() {
    MyApplicationTheme {
        Codelab3()
    }
}
