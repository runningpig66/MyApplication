package com.example.myapplication.ui

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.utils.PhonePreviews

/**
 * @author runningpig66
 * @date 2026-05-20
 * @time 8:09
 *
 * 16.【视频】derivedStateOf()-——和-remember()-有什么区别？.mp4
 *
 * 关于跨组件传参时的“状态提升陷阱”与 derivedStateOf 失效机制的底层说明：
 *
 * 本示例揭示了 Compose 架构中极其重要且容易踩坑的现象：当响应式状态被解包为普通值并跨函数传递时，
 * 会导致下游的派生状态（derivedStateOf）彻底丧失监听与响应能力。这在工程中被称为经典的“状态提升陷阱”。
 *
 * 在依赖图谱的构建阶段，由于顶层状态 name 使用了 by 属性委托，当它被作为参数传递给子组件 ProcessedName(name) 时，
 * 底层在此刻发生了隐式的 getValue() 调用。这意味着对状态的真实读取动作发生在顶层 Codelab5_4 函数的作用域内。
 * 全局快照系统因此记录了由底层 MutableState 直指外层顶层函数的依赖映射：[MutableState (name) -> RecomposeScope (Codelab5_4)]
 * 当（参数 Diff 校验通过）进入 ProcessedName 函数内部时，该函数接收到的仅仅是一个已经完成求值的纯粹的 String 对象，其背后不再附带任何可供监听的 State 代理体系。
 *
 * 这种传值而非传状态的物理隔离，直接导致了子组件内部 processedName1（使用 derivedStateOf）的瘫痪。
 * 当 derivedStateOf 执行内部闭包时，它试图收集状态对象的读取动作以建立追踪记录，但面对的仅仅是一个普通的局部字符串变量。
 * 因此，它未建立任何上游依赖，彻底沦为孤岛。当点击事件将外层状态修改为新值时，外层函数触发重组并将新字符串向下传递，
 * 但内部的 derivedStateOf 由于从未感知到依赖变脏，在重组预检时会固执地认为自身依然 Clean，从而直接返回首次运行的旧缓存，导致 UI 拒绝更新。
 *
 * 相比之下，内部的 processedName2（带参 remember）能够正确运转，正是因为它剥离了对状态流转的依赖，转而依赖普通的参数比对机制。
 * 外层重组带动内层重组时，remember 发现传入的纯数据参数发生了实质性改变，从而强制废弃缓存并重新执行大写转换闭包，完成了界面的正确渲染。
 *
 * 此外，本示例还验证了底层的状态突变拦截策略（SnapshotMutationPolicy）。若连续两次点击试图将状态修改为相同的字符串，
 * 底层的 MutableState 在赋值拦截期就会通过内容比对发现毫无变化，进而直接阻断写通知的上报动作。
 * 全局快照系统处于静默状态，任何依赖项均不会被标记为失效，这从物理源头上扼杀了包括外层重组在内的所有后续流转步骤。
 *
 * 最终架构规范指引：在面对只接收纯数据（Pure Data）的无状态组件（Stateless Composable）时，
 * 严禁使用 derivedStateOf 来处理参数的派生计算。若参数加工成本高昂，**应当使用带参数的 remember 进行缓存。**
 * 若业务架构强制要求使用 derivedStateOf，则必须在函数签名中直接传递 State<T> 对象引用，将解包取值的动作严格延后至 derivedStateOf 的闭包内部。
 *
 * notes: 附录：Compose 状态读取时机解析——属性委托 (by) 与引用赋值 (=) 的底层差异.md
 */
@Composable
fun Codelab5_4() {
    //val name: MutableState<String> = remember { mutableStateOf("running") } // SAME
    var name: String by remember { mutableStateOf("running") }

    Log.d(TAG, "Recompose 0")

    //ProcessedName(name.value) { // SAME
    ProcessedName(name) {
        //name.value = "pig" // SAME
        name = "pig"
    }
}

@Composable
private fun ProcessedName(
    name: String,
    onClick: () -> Unit
) {
    /* processedName1 重组日志：Recompose 0 -> Recompose 1 -> Recompose 2 -> Recompose 3 */
    //val processedName1 by remember { derivedStateOf { name.uppercase() } }

    /* processedName2 重组日志：Recompose 0 -> Recompose 1 -> Recompose 2 -> Recompose 3 */
    val processedName2 = remember(name) { name.uppercase() }

    Log.d(TAG, "Recompose 1")

    Scaffold { paddingValues ->
        Log.d(TAG, "Recompose 2")
        Column(
            modifier = Modifier.padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Log.d(TAG, "Recompose 3")
            Text(
                text = processedName2,
                fontSize = 24.sp,
                modifier = Modifier
                    .padding(16.dp)
                    .clickable(onClick = onClick)
            )
        }
    }
}

@PhonePreviews
@Composable
fun Codelab5_4Preview() {
    MyApplicationTheme {
        Codelab5_4()
    }
}
