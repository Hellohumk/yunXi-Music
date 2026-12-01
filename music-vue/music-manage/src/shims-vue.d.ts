/* eslint-disable */
// 导入Vue 3和Vue Router 4的正确类型
import { defineComponent } from 'vue';
import { Router, RouteLocationNormalizedLoaded } from 'vue-router';

// 声明Vue单文件组件的类型
declare module "*.vue" {
  const component: ReturnType<typeof defineComponent>;
  export default component;
}

// 扩展Vue 3的ComponentCustomProperties接口（关键）
declare module '@vue/runtime-core' {
  interface ComponentCustomProperties {
    $router: Router;
    $route: RouteLocationNormalizedLoaded;
  }
}

// 兼容旧版Vue的类型声明（可选）
declare module "vue" {
  interface Component {
    $router: Router;
    $route: RouteLocationNormalizedLoaded;
  }
}

// 响应体接口定义
declare global {
  interface ResponseBody {
    code: string;
    success: boolean;
    message: string;
    type: string;
    data?: any;
  }
}