// RMI服务相关类型定义
declare module '@/services/rmiService' {
  export interface RmiService {
    fetchData(query: string): Promise<string>;
    saveData(key: string, value: string): Promise<string>;
    calculate(a: number, b: number): Promise<string>;
  }

  export const rmiService: RmiService
}
