package com.example.myapplication.ui

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.utils.PhonePreviews

/**
 * @author runningpig66
 * @date 2026-05-20
 * @time 5:46
 *
 * 16.【视频】derivedStateOf()-——和-remember()-有什么区别？.mp4
 *
 * 1. 关于复杂数据结构（List）下 derivedStateOf 与带参 remember 的流转差异及智能重组说明：
 *
 * 本示例将基础状态从单一字符串升级为 SnapshotStateList，揭示了在面对内部状态突变而内存引用不变的复杂对象时，
 * 带参 remember 会产生严重的逻辑失效，而 derivedStateOf 依然能够保证状态的正确流转。
 *
 * 对于 processedName1（带参 remember），当闭包执行 map 遍历时，对列表的真实读取行为直接暴露在了当前代码的上下文中。
 * 全局快照记录的依赖依然是：[SnapshotStateList -> RecomposeScope (Codelab5_3)]
 * 当通过点击事件向列表中添加元素时，SnapshotStateList 向快照系统上报突变，导致外层作用域被标记失效并触发重组。
 * 然而，当代码再次执行到 remember 时，由于底层列表仅仅是增加了内部元素，其自身的对象引用（内存地址）并未发生任何改变。
 * remember 的底层对比机制判断新旧参数的引用完全一致，从而拒绝重新执行内部的映射闭包。
 * 这种基于引用的拦截直接导致缓存无法刷新，最终造成界面彻底丧失对新增元素的响应能力。
 *
 * 对于 processedName2（derivedStateOf），对列表元素的读取与映射操作被严密封装在派生状态的闭包内部。
 * 快照系统构建了从 SnapshotStateList 指向 DerivedState 的精准依赖。当列表元素增加时，DerivedState 首先被标记为脏数据。
 * 在调度器的惰性预检阶段，DerivedState 重新执行闭包，由于 map 操作产生并返回了一个包含了新元素的全新 List 对象，
 * 新旧产物的 Diff 校验确认为不相等。拦截器随之放行，准确无误地触发了下游 UI 作用域的重组，保证了界面的正确渲染。
 * 依赖：[DerivedState (processedName2) -> RecomposeScope (Scaffold 内部闭包)]
 * [SnapshotStateList (names) -> DerivedState (processedName2)]
 *
 * 此外，本示例的日志输出直观地验证了 Compose 编译器的智能重组（Smart Recomposition）机制。
 * 当 processedName2 触发重组时，函数顶层的日志并未打印，重组动作严格限制在了 Scaffold 的内部闭包中。
 * 这是因为编译器在编译期进行了作用域优化，精准识别到真正读取 processedName2 状态的动作发生在 for 循环所在的最小局部闭包内。
 * 系统自动将重组的失效边界向内收缩，跳过了外部无需刷新的静态节点，实现了渲染性能的最大化。
 *
 * 2. 关于带参 remember 在复杂数据结构下引发的动态依赖擦除现象的补充说明：
 *
 * 在上述场景中，使用带参 remember 声明的 processedName1 不仅会导致界面无法响应更新，还会引发更隐蔽的底层依赖断裂问题。
 * 当第一次向列表中添加元素时，列表突变会正常触发当前作用域的首次重组。然而，在本次重组重新执行到 remember 代码块时，
 * 由于传入的列表内存引用未发生改变，remember 底层的参数比对机制会拦截并跳过其映射闭包的执行。
 *
 * 这种闭包跳过机制直接触发了 Compose 快照系统极其严苛的动态依赖追踪机制。由于闭包未执行，代码流中对列表内部元素的真实读取动作随之缺失。
 * 在本次重组周期结束时，底层的快照跟踪器进行复盘清算，发现当前作用域在本次执行流中并未实际读取该列表状态。
 * 基于依赖按需重建的原则，系统会判定当前作用域已不再依赖该列表，进而直接从全局哈希表中擦除两者之间的映射记录。
 *
 * 依赖记录的物理擦除，使得当前 UI 作用域彻底沦为状态追踪图谱中的孤岛。在此之后的任何列表添加操作，
 * 虽然上游状态对象发生了真实的写突变，但由于快照系统查表无果，调度器将保持完全静默。这从底层解释了为何后续的点击操作不仅无法更新界面，
 * 甚至连重组日志都会完全消失，深刻揭示了当状态读取动作被不当的缓存机制阻断时，将引发不可逆的状态响应失效。
 *
 * notes: 附录：Compose 状态读取时机解析——属性委托 (by) 与引用赋值 (=) 的底层差异.md
 */
@Composable
fun Codelab5_3() {
    val names = remember { mutableStateListOf("running", "pig") }

    /* processedName1 重组日志：Recompose 1 -> Recompose 2 -> Recompose 3 */
    val processedName1 = remember(names) { names.map { it.uppercase() } }

    /* processedName2 重组日志：Recompose 2 -> Recompose 3 */
    //val processedName2 by remember { derivedStateOf { names.map { it.uppercase() } } }

    Log.d(TAG, "Recompose 1")

    Scaffold { paddingValues ->
        Log.d(TAG, "Recompose 2")
        Column(
            modifier = Modifier.padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Log.d(TAG, "Recompose 3")
            for (processedName in processedName1) {
                Text(
                    text = processedName,
                    fontSize = 24.sp,
                    modifier = Modifier
                        .padding(16.dp)
                        .clickable(onClick = {
                            names.add("fight")
                        })
                )
            }
        }
    }
}

@PhonePreviews
@Composable
fun Codelab5_3Preview() {
    MyApplicationTheme {
        Codelab5_3()
    }
}
