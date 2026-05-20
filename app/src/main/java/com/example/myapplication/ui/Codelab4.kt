package com.example.myapplication.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.utils.PhonePreviews

/**
 * @author runningpig66
 * @date 2026-05-18
 * @time 2:54
 *
 * 15.【视频】重组的性能风险和智能优化、@Stable.mp4
 *
 * 在现代 Compose 架构中，重组的拦截机制因 Strong Skipping Mode 的引入而发生改变。旧版编译器强依赖 @Stable 注解和 equals 方法拦截重组，
 * 遇到无注解的可变类则强制重组。而在新机制下，编译器优先执行实例引用比对（===）。无论类是否被 @Stable 修饰，
 * 或属于 data class 还是普通 class，只要对象内存引用未变，系统均会直接跳过重组。
 * 因此，若在不改变对象引用的前提下修改内部的普通 var 变量，将无法触发重组刷新。这也意味着在 Compose 中使用普通可变属性存在状态不同步的风险。
 *
 * 上述机制界定了工程中 data class 与普通 class 的使用场景。对于充当纯数据载体的网络响应或数据库实体，应使用全属性为 val 的 data class。
 * 只读限制确保数据变更必须伴随新实例的创建，使底层能安全依赖 equals 进行精准的结构相等性拦截，此类场景通常无需手动添加 @Stable。
 * 反之，对于生命周期较长、需频繁改变内部状态的 State Holder（状态控制器），必须使用普通 class。若强行在此类容器上使用 data class，
 * 其自动生成的 equals 往往只能比较主构造器参数而忽略类体内的可变状态，且自动生成的 copy() 方法极易被误用并克隆出新对象，从而破坏单一数据源原则，导致状态追踪断裂。
 *
 * 为在对象内存引用不变的前提下安全驱动 UI 刷新，状态控制器内部需摒弃普通 var，采用 by mutableStateOf 进行状态代理。
 * 此模式将重组驱动源从被动的参数比对（Parameter-driven）转为主动的状态驱动（State-driven）。当状态代理捕获赋值操作时，
 * 可绕过外部参数传递的引用比对拦截，直接通过 writeObserver 向快照系统发送 Invalidation（失效）通知。借助这种内部通知机制，
 * State Holder 无需修改内存地址即可强制唤醒依赖它的 Composable 进行重组，此时添加 @Stable 注解主要用于向编译器声明架构契约。
 *
 * 即便采用了 mutableStateOf 代理，仍需注意编译器的嵌套推断机制（Nested Instability）。编译器评估类的稳定性时，会递归检查其所有公开属性。
 * 若状态类自身封装完善，但其持有的子对象内部包含普通的 var 变量，编译器会判定存在深层数据被篡改且无法上报的风险，
 * 进而将最外层父类判定为不稳定（Unstable）。因此，构建响应式系统时需确保对象引用链上的每一环均符合规范，避免出现脱离 Snapshot 系统监控的状态盲区。
 */
@SuppressLint("UnrememberedMutableState")
@Composable
fun Codelab4() {
    var name by mutableStateOf("running")
    val user1 = User("tian")
    val user2 = User("tian")
    var user = user1

    Scaffold { paddingValues ->
        println("Recompose Scope Test 1")
        Column(modifier = Modifier.padding(paddingValues)) {
            println("Recompose Scope Test 2")
            Heavy(user)
            Text(text = name, modifier = Modifier.clickable {
                name = "pig"
                user.name = "yanyu"
            }, fontSize = 24.sp)
        }
    }
}

@Composable
fun Heavy(user: User) {
    println("Recompose Scope Test 3: ${user.name}")
    Text(text = "Heavy: ${user.name}", fontSize = 24.sp)
}

//@Stable
// data class User(val name: String)
// class User(var name: String)
class User(name: String) {
    var name by mutableStateOf(name)
}

/*@Stable
class User(name: String, company: Company) {
    var name by mutableStateOf(name)
    var company: Company by mutableStateOf(company)
}

class Company(var address: String)*/

@PhonePreviews
@Composable
fun Codelab4Preview() {
    MyApplicationTheme {
        Codelab4()
    }
}
