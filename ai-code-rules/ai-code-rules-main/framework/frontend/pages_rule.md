---
trigger: manual
alwaysApply: false
---
# pages模块规范


## 模版规范

### 结构规范

- 规则
    - 禁止 `v-if` 与 `v-for` 作用于同一标签，`v-if`应控制外层容器
    - 严格使用 Flexbox/Grid 进行响应式布局，不允许随意使用 `position: absolute`
- ✅ 正例：
    ```html
    <div v-if="isVisible" class="flex items-center justify-center"> 
        <template v-for="datum in data">
            <div>{{datum.content}}</div>
        </template>
    </div>
    ```


### 组件规范

- 规则：
    - 包含复杂交互的元素（如日期选择器、表格、模态窗等）统一基于 Ant Design Vue 官方组件进行开发
    - 组件样式需严格对标业务设计稿，antdv样式修改方式如下：
        - 常规组件样式：修改常规组件样式时，必须在带有 `scoped` 的样式块中配合 `:deep()` 深度选择器进行局部覆盖，严禁编写全局污染样式
        - 外挂组件样式：对于挂载在 `body` 上的组件（如声明式的 `Modal`、`Drawer`、`Select` 浮层，以及命令式的 `notification`、`message` 等），必须通过对应的配置项（如 `wrapClassName`、`popupClassName` 或 `className`）指定唯一的业务类名。其定制样式需统一编写在全局样式文件中，且必须以该业务类名作为外层包裹进行嵌套，严禁不加包裹直接修改 `.ant-modal`、`.ant-notification` 等官方底层类名
- ✅ 正例：
    ```ts
    <script setup lang="ts">
    import { notification } from 'ant-design-vue';

    notification.open({
        message: '业务通知',
        description: '这是一条带有业务定制样式的通知。',
        className: 'biz-payment-notification',
    });
    </script>

    <template>
        <a-modal v-model:open="visible" wrap-class-name="user-edit-modal">
            <a-date-picker class="w-full" />
        </a-modal>
    </template>

    <style scoped lang="scss">
    :deep(.ant-picker) { border-radius: 8px; }
    </style>

    <style lang="scss">
    .user-edit-modal {
        .ant-modal-header { background: #f0f2f5; }
    }
    .ant-notification {
        .biz-payment-notification {
            background-color: #f6ffed;
            border: 1px solid #b7eb8f;
        }
    }
    </style>
    ```


### 图标规范

- 规则
    - 图标尽量从Font Awesome Free或Ant Design Icon中获取
- ✅ 正例：
    ```html
    <font-awesome-icon :icon="['fab', 'github']" />
    <up-outlined />
    ```


### 资源加载规范

- 规则：
    - 首屏线以下图片必须使用懒加载（`v-lazy`），禁止一次性加载所有图片
- ✅ 正例：
    ```html
    <!--图片懒加载-->
    <img v-lazy="{
        src: item.imageUrl,
        loading: 'https://devtool.tech/api/placeholder/256/192?text=加载中...&color=#555555&bgColor=#EFEFEF',
        error: 'https://devtool.tech/api/placeholder/256/192?text=加载失败&color=#555555&bgColor=#EFEFEF',
        delay: 50,
        lifecycle: {}
    }" alt="描述" />
    ```

### 列表渲染规范

- 规则：
    - 列表渲染必须加`key`，且`key`必须是唯一标识（禁止使用索引）
    - 大列表必须使用虚拟滚动（`vue-virtual-scroller`），数据量>100条强制使用
- ✅ 正例：
    ```vue
    <template>
        <!-- 普通列表 -->
        <div v-for="item in list" :key="item.id">
            {{ item.name }}
        </div>
        
        <!-- 大列表 -->
        <recycle-scroller style="height: 500px" :items="data" :item-size="100" key-field="id" :buffer="200">
            <template #default="{ item }">
                <div class="h-[100px] flex items-center justify-center">
                    {{ item.name }}
                </div>
            </template>
        </recycle-scroller>
    </template>
    ```


## 样式规范

- 规则：
  - 禁止编写全局污染样式，所有组件样式需添加 `scoped` 标识
  - 优先使用 TailwindCSS 原子类实现页面样式，减少自定义样式编写
  - 通过 Scss 的嵌套、变量、混合器等特性优化样式层级与复用结构
  - 避免动态类名拼接（如`w-[${width}]`）
  - 颜色直接遵循设计稿颜色，不得使用 TailwindCSS 原子类
  - `class` 命名需遵循语义化原则（如 `user-card/action-btn`），禁止使用无意义命名（如 `box1/content-left`）
- ✅ 正例
  ```vue
  <script setup lang="ts">
  </script>
  <template>
  	<div class="container mx-auto px-4">
      <button class="action-btn bg-blue-500">查询</button>
      <button class="action-btn bg-yellow">清空</button>
  	</div>
  </template>
  <style scoped lang="scss">
  .action-btn {
    // 使用 @apply 提取重复样式
  	@apply px-4 py-2 rounded-lg text-white;
  }
  </style>
  ```



## 脚本规范

### 结构规范

- 禁止使用Options API，统一使用`<script setup lang="ts">`的组合式API
- 依赖导入：
  - 外部依赖（接口、路由、Store）通过静态`import`方式引入，便于测试时模拟替换
  - 导入语句顺序规则：vue内置模块 > 第三方模块 > 项目全局模块 > 页面/组件内模块 > 类型导入
- 响应式数据命名需遵循语义化 + 类型标识原则（如`userInfo`，`isLoading`，`fetchUserList`）
- 路由处理：**仅**允许**菜单级别组件**读取`route`、操作 `router`，模块级别组件禁止直接操作路由


### 计算属性与侦听器规范

- 规则：
  - 复杂计算逻辑必须使用`computed`，禁止在模板中写复杂表达式
  - 侦听器必须指定`immediate`/`deep`等选项，禁止裸写
- ✅ 正例：
  ```vue
  <script setup lang="ts">
  // 计算属性
  const fullName = computed(() => {
    return `${user.firstName} ${user.lastName}`
  })
  
  // 侦听器
  watch(
    () => user.id,
    (newVal, oldVal) => {
      if (newVal) fetchUserInfo(newVal)
    },
    { immediate: true, deep: false }
  )
  </script>
  ```


### 生命周期规范

- 规则：
	- 副作用逻辑必须封装在`onMounted`/`onUnmounted`中，禁止裸写
- ✅ 正例：
  ```vue
  <script setup lang="ts">
  import { onMounted, onUnmounted } from 'vue'
  
  let timer: number | null = null
  
  onMounted(() => {
    timer = window.setInterval(() => {
      // 定时逻辑
    }, 1000)
  })
  
  onUnmounted(() => {
    if (timer) clearInterval(timer) // 必须清理副作用
  })
  </script>
  ```
  
### 异步请求规范

- 规则：
	- 无依赖关系的异步请求 / 任务，禁止串行使用 await，必须通过`Promise.all` 并行执行
	- 单个异步任务的 await 需确保必要性，禁止在同步代码中无意义使用 await
- ✅ 正例：
  ```ts
  // 并行执行无依赖的多个请求（推荐）
  const fetchData = async () => {
    // 先定义所有异步任务（不立即 await）
    const userTask = fetchUserInfo()
    const orderTask = fetchUserOrder()
    const goodsTask = fetchGoodsList()
  
    // 并行执行，总耗时≈最慢的那个请求，而非三者之和
    const [userInfo, orderList, goodsList] = await Promise.all([
      userTask,
      orderTask,
      goodsTask
    ])
    // 处理数据
    console.log(userInfo, orderList, goodsList)
  }
  // 有依赖的任务可串行（合理使用 await）
  const fetchDetail = async (id: number) => {
    const basicInfo = await fetchBasicInfo(id)
    // 依赖基础信息的详情请求，串行是合理的
    const detailInfo = await fetchDetailInfo(basicInfo.detailId)
    return detailInfo
  }
  ```


## 组件通信规范

### 父子组件通信

- 规则：
	- 优先使用Props/Emits，禁止滥用`$parent`/`$children`
	- Props 必须使用TypeScript接口定义，禁止使用数组语法
	- Emits 必须显式定义，禁止隐式触发未声明的事件
	- 事件命名使用`kebab-case`，并遵循`动词+名词`格式
- ✅ 正例1：父组件传递到子组件
	```ts
  interface Props {
    userId: number
    userName?: string
  }
  
  withDefaults(defineProps<Props>(), {
    userName: ''
  })
	```
- ✅ 正例2：子组件传递到父组件
  ```ts
  // 子组件
  const emit = defineEmits<{
    (e: 'user-click', id: number): void
    (e: 'user-update', data: IUserInfo): void
  }>()
  const handleClick = () => {
    emit('user-click', userId)
  }
  ```
  ```vue
  // 父组件
  <ChildComponent @user-update="handleUpdate" />
  ```


### 全局通信

- 规则：
    - 慎用注入：避免滥用 `provide/inject` 语法，防止状态管理链路混乱、难以追溯
    - 单一职责：View 页面仅做数据消费和 UI 渲染，复杂业务逻辑封装在 Pinia Store 中，禁止在页面内编写大量数据处理逻辑
    - 按需引入：仅导入页面所需的 Store 方法 / 数据，禁止全量导入后未使用，减少资源占用
    - 状态隔离：页面仅读取 / 调用当前业务域的 Store，禁止跨域修改其他业务 Store 的状态（如用户页禁止直接修改订单 Store）
- ✅ 正例：
    ```ts
    import { useUserStore } from '@/stores/modules/user'
    // Store实例化：页面顶部统一声明，命名为「业务域+Store」（如userStore）
    const userStore = useUserStore()
    
    // 状态修改：仅通过Action调用，禁止页面直接修改State
    const handleUpdateName = () => {
        userStore.updateUserNameAction('新用户名')
    }
    
    // 状态解构：保留响应式
    const { userInfo } = storeToRefs(userStore)
    ```
- ❌反例：
    ```ts
    userStore.userInfo = { name: '直接修改' } // 必须通过Action修改
    
    const handleClick = () => {
        const userStore = useUserStore() // 应在页面顶部统一声明
        userStore.fetchUserInfoAction(1)
    }
    
    // 错误示例（失去响应式）
    const { userInfo } = userStore 
    ```


## 数据展示规范

- 规则：
  - 统一技术栈：
    - 常规统计图表：统一基于 ECharts 开发
    - 拓扑类图形（树形结构图、关联网络图）：统一采用 AntV G6 渲染
    - 层级数据容器：树形表格基于 AntDV Table 实现；树形列表基于 AntDV Tree 实现
  - 按需引入模块：所有可视化相关库均遵循按需引入原则，禁止全量导入完整包
    - ECharts: 仅导入当前业务所需图表、坐标系、交互组件
    - AntV G6: 按需导入图布局、节点、边、交互插件
    - AntDV Table、Tree: 仅引入当前业务用到的组件
  - 响应式适配：所有图表、树形容器均须支持容器尺寸自适应，禁止写死固定宽高
    - ECharts、AntV G6: 通过 `ResizeObserver` 监听容器尺寸变化，自动重绘
    - AntDV Table、Tree: 宽高跟随父容器弹性自适应，内容溢出时提供滚动
