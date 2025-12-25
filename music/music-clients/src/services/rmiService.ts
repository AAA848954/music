import axios, { AxiosResponse } from 'axios'

const API_BASE_URL = process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080'

export interface RmiService {
  fetchData(query: string): Promise<string>;
  saveData(key: string, value: string): Promise<string>;
  calculate(a: number, b: number): Promise<string>;
}

class RmiServiceImpl implements RmiService {
  async fetchData (query: string): Promise<string> {
    try {
      const response: AxiosResponse<string> = await axios.get(`${API_BASE_URL}/api/rmi/fetch`, {
        params: { query }
      })
      return response.data
    } catch (error) {
      console.error('Error fetching data via RMI:', error)
      throw error
    }
  }

  async saveData (key: string, value: string): Promise<string> {
    try {
      const response: AxiosResponse<string> = await axios.post(`${API_BASE_URL}/api/rmi/save`, null, {
        params: { key, value }
      })
      return response.data
    } catch (error) {
      console.error('Error saving data via RMI:', error)
      throw error
    }
  }

  async calculate (a: number, b: number): Promise<string> {
    try {
      const response: AxiosResponse<string> = await axios.get(`${API_BASE_URL}/api/rmi/calculate`, {
        params: { a, b }
      })
      return response.data
    } catch (error) {
      console.error('Error calculating via RMI:', error)
      throw error
    }
  }
}

export const rmiService: RmiService = new RmiServiceImpl()
