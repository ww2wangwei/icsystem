/// <reference types="vite/client" />

// Tawk.to环境变量类型定义
interface ImportMetaEnv {
  readonly VITE_API_BASE_URL: string;
  readonly VITE_TAWK_PROPERTY_ID: string;
  readonly VITE_TAWK_WIDGET_ID: string;
  readonly VITE_TAWK_LANGUAGE: string;
  readonly VITE_TAWK_THEME: string;
  readonly VITE_TAWK_ENABLED: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}