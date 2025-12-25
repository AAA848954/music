interface ImportMetaEnv {
    readonly VITE_BASE_URL: string; // 声明 VITE_BASE_URL 的类型
}

interface ImportMeta {
    readonly env: ImportMetaEnv;
}
