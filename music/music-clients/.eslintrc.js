module.exports = {
  root: true,
  env: {
    browser: true,
    es2021: true,
    node: true
  },
  parser: 'vue-eslint-parser', // 处理 .vue 文件
  parserOptions: {
    parser: '@typescript-eslint/parser', // 解析 <script lang="ts">
    ecmaVersion: 12,
    sourceType: 'module'
  },
  extends: [
    'plugin:vue/vue3-essential',
    'plugin:@typescript-eslint/recommended', // TypeScript 推荐规则
    'standard'
  ],
  plugins: [
    'vue',
    '@typescript-eslint'
  ],
  rules: {

    'no-unused-vars': 'off',

    '@typescript-eslint/no-unused-vars': 'off',

    // 允许 async-await
    'generator-star-spacing': 'off',

    // 允许在开发环境使用 debugger，生产环境报错
    'no-debugger': process.env.NODE_ENV === 'production' ? 'error' : 'off',

    // 可以根据项目需求自定义 TS 规则，例如：
    '@typescript-eslint/no-explicit-any': 'off',

    // 关闭必须声明返回值
    '@typescript-eslint/explicit-function-return-type': 'off',

    'no-multiple-empty-lines': 'off',

    'vue/multi-word-component-names': 'off'
  }
}
