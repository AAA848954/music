<template>
  <div class="rmi-demo">
    <h2>Java RMI 演示</h2>

    <div class="demo-section">
      <h3>获取数据</h3>
      <input v-model="fetchQuery" placeholder="输入查询参数">
      <button @click="onFetchData">获取数据</button>
      <p>结果: {{ fetchResult }}</p>
    </div>

    <div class="demo-section">
      <h3>保存数据</h3>
      <input v-model="saveKey" placeholder="键">
      <input v-model="saveValue" placeholder="值">
      <button @click="onSaveData">保存数据</button>
      <p>状态: {{ saveStatus }}</p>
    </div>

    <div class="demo-section">
      <h3>计算</h3>
      <input type="number" v-model.number="numA" placeholder="数字A">
      <input type="number" v-model.number="numB" placeholder="数字B">
      <button @click="onCalculate">计算</button>
      <p>结果: {{ calculateResult }}</p>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent } from 'vue'
import { rmiService } from '@/services/rmiService'

interface RmiDemoData {
  fetchQuery: string;
  fetchResult: string;
  saveKey: string;
  saveValue: string;
  saveStatus: string;
  numA: number;
  numB: number;
  calculateResult: string;
}

export default defineComponent({
  name: 'RmiDemo',
  data (): RmiDemoData {
    return {
      fetchQuery: '',
      fetchResult: '',
      saveKey: '',
      saveValue: '',
      saveStatus: '',
      numA: 0,
      numB: 0,
      calculateResult: ''
    }
  },
  methods: {
    async onFetchData (): Promise<void> {
      try {
        this.fetchResult = '加载中...'
        const result = await rmiService.fetchData(this.fetchQuery)
        this.fetchResult = result
      } catch (error: any) {
        this.fetchResult = `错误: ${error.message}`
      }
    },

    async onSaveData (): Promise<void> {
      try {
        this.saveStatus = '保存中...'
        const result = await rmiService.saveData(this.saveKey, this.saveValue)
        this.saveStatus = result
      } catch (error: any) {
        this.saveStatus = `错误: ${error.message}`
      }
    },

    async onCalculate (): Promise<void> {
      try {
        this.calculateResult = '计算中...'
        const result = await rmiService.calculate(this.numA, this.numB)
        this.calculateResult = result
      } catch (error: any) {
        this.calculateResult = `错误: ${error.message}`
      }
    }
  }
})
</script>

<style scoped>
.rmi-demo {
  padding: 20px;
  max-width: 600px;
  margin: 0 auto;
}

.demo-section {
  margin-bottom: 20px;
  padding: 15px;
  border: 1px solid #ddd;
  border-radius: 5px;
}

input {
  display: block;
  margin: 5px 0;
  padding: 8px;
  width: 100%;
  box-sizing: border-box;
}

button {
  padding: 8px 15px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-top: 10px;
}

button:hover {
  background-color: #45a049;
}
</style>
