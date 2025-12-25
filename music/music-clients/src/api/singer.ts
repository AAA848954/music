import { get } from '@/utils/request'

export const getAllSinger = () => get<any>('singer')
export const getSingerOfSex = (sex: number) => get<any>(`singer/sex/detail?sex=${sex}`)
