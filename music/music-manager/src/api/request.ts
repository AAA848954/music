import axios from 'axios'
import router from '../router'

const BASE_URL = "http://localhost:8888"


axios.defaults.timeout = 5000 // 超时时间设置
axios.defaults.baseURL = BASE_URL
axios.defaults.headers.post['Content-Type'] =
    'application/x-www-form-urlencoded;charset=UTF-8'//表单提交格式

// 响应拦截器
axios.interceptors.response.use(
  response => {
    // 如果返回的状态码为200，说明接口请求成功，可以正常拿到数据
    // 否则的话抛出错误
    if (response.status === 200) {
      return Promise.resolve(response)
    } else {
      return Promise.reject(response)
    }
  },
  // 服务器状态码不是2开头的的情况
  error => {
    if (error.response.status) {
      switch (error.response.status) {
        // 401: 未登录
        case 401:
          router.replace({
            path: "/",
            query: {
            },
          }).then();
          break;
        case 403:
          setTimeout(() => {
            router.replace({
              path: "/",
              query: {
              },
            }).then();
          }, 1000);
          break;
        // 404请求不存在
        case 404:
           console.log('666,请求页面飞到火星去了')
          break;
      }
      return Promise.reject(error.response);
    }
  }
)

export function getBaseURL() {
  return BASE_URL;
}

/**
 * 封装get方法
 */
export function get(url:any, params?: object) {
  return new Promise((resolve, reject) => {
    axios.get(url, params).then(
      response => resolve(response.data),
      error => reject(error)
    )
  });
}

/**
 * 封装post请求
 */
export function post(url:any, data = {}) {
  return new Promise((resolve, reject) => {
    axios.post(url, data).then(
      response => resolve(response.data),
      error => reject(error)
    );
  });
}

/**
 * 封装delete请求
 */
// export function deletes(url:any, data = {}) {
//   return new Promise((resolve, reject) => {
//     axios.delete(url, data).then(
//       response => resolve(response.data),
//       error => reject(error)
//     );
//   });
// }

/**
 * 封装put请求
 */
// export function put(url:any, data = {}) {
//   return new Promise((resolve, reject) => {
//     axios.put(url, data).then(
//       response => resolve(response.data),
//       error => reject(error)
//     );
//   });
// }
