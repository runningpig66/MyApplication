package com.example.myapplication.ui

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
 * 关于通过传递 State 引用修复 derivedStateOf 监听链路及智能重组边界的底层说明：
 *
 * 本示例作为 Codelab5_4 的对照组，演示了如何通过直接向下游传递状态对象引用（State<T>）来突破“状态提升陷阱”，
 * 从而使子组件内部的 derivedStateOf 满血复活，重新获得对源状态的完整监听与响应能力。
 *
 * 在依赖构建阶段，外层函数 Codelab5_5 仅负责创建 MutableState 对象，并将其内存引用直接作为参数传递给子组件 ProcessedName()。
 * 由于在整个参数传递过程中并未发生任何真实的取值动作（即未调用 .value 或 getValue()），外层函数及子组件的顶层作用域完美实现了依赖隔离。
 * 真正的取值动作被严格延后并封存在了 derivedStateOf 的内部闭包中。因此，快照系统构建了极其精准的局部依赖链：
 * 底层 MutableState 直接指向 DerivedState，而 DerivedState 仅指向真正读取了其计算产物的下游 Scaffold 局部作用域。
 *
 * 当点击事件触发源状态突变时，底层的查表与失效流转展现出了 Compose 极致的智能重组（Smart Recomposition）特性。
 * MutableState 首先将依赖它的 DerivedState 标记为脏数据。在惰性预检阶段，DerivedState 重新读取 .value 并执行闭包，
 * Diff 校验确认新旧产物发生实质变化后，调度器精准引爆下游的 Scaffold 局部作用域。由于外层函数及 ProcessedName 的顶层均未被记录任何读依赖，
 * 它们被调度器彻底跳过。这从物理层面解释了为何重组日志中只存在局部作用域的执行记录，而完全没有外层重组的触发。
 *
 * 最终架构规范评估：虽然直接传递 State<T> 能够维持 derivedStateOf 的响应链路畅通，并利用智能重组实现了渲染性能的极致压榨，
 * 但这种做法在工程架构上存在明显的妥协。它迫使原本应当只接收纯数据（Pure Data）的子组件与 Compose 框架的状态容器产生了强耦合，
 * 破坏了单向数据流中“无状态组件（Stateless）”的纯粹性与通用可复用性。在实际业务落地时，开发者必须在
 * “追求极致的局部重组性能（下发 State 对象）”与“维护组件的纯粹复用性（下发解包值 + 内部使用带参 remember）”之间，结合具体的重组开销做出谨慎的权衡。
 *
 * notes: 附录：Compose 状态读取时机解析——属性委托 (by) 与引用赋值 (=) 的底层差异.md
 */
@Composable
fun Codelab5_5() {
    val name: MutableState<String> = remember { mutableStateOf("running") }

    Log.d(TAG, "Recompose 0")

    ProcessedName(name) {
        name.value = "pig"
    }
}

@Composable
private fun ProcessedName(
    name: State<String>,
    onClick: () -> Unit
) {
    /* processedName1 重组日志：Recompose 2 -> Recompose 3 */
    val processedName1 by remember { derivedStateOf { name.value.uppercase() } }

    Log.d(TAG, "Recompose 1")

    Scaffold { paddingValues ->
        Log.d(TAG, "Recompose 2")
        Column(
            modifier = Modifier.padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Log.d(TAG, "Recompose 3")
            Text(
                text = processedName1,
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
fun Codelab5_5Preview() {
    MyApplicationTheme {
        Codelab5_5()
    }
}
