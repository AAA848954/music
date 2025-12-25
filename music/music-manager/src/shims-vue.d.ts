
interface Result<T = any> {
  code: number; // 后端返回的状态码（通常 0 表示成功，非 0 表示失败）
  msg: string;  // 后端返回的消息（如"删除成功"、"操作失败"）
  data: T;      // 后端返回的具体数据（泛型，根据接口实际返回内容动态指定）
}
// 定义单个用户的结构
interface UserList {
  id: number;
  username: string;
  password: string;
  sex: 0 | 1; // 0/1 表示性别
  phoneNum: string | null | "";
  email: string | null | "";
  birth: string;
  introduction: string;
  location: string;
  avator: string;
  createTime: string;
  updateTime: string;
}
// 定义歌曲结构
interface Song {
  id: number;               // 歌曲ID
  singerId: number;         // 歌手ID
  name: string;             // 歌曲名称（含歌手）
  introduction: string;     // 歌曲简介
  createTime: string;       // 创建时间
  updateTime: string;       // 更新时间
  pic: string;              // 歌曲封面图片路径
  lyric: string;            // 歌词（带时间戳格式）
  url: string;              // 歌曲音频文件路径
}
// 定义歌单结构
interface SongList {
  id: number;               // 歌单ID
  title: string;            // 歌单标题
  pic: string;              // 歌单封面图片路径
  style: string;            // 歌单风格（如 "欧美-轻音乐"）
  introduction: string;     // 歌单简介
}
// 定义歌手结构
interface Singer {
  id: number;               // 歌手ID
  name: string;             // 歌手名称
  sex: 0 | 1;               // 性别（0: 女，1: 男）
  pic: string;              // 歌手图片路径
  birth: string;            // 出生日期
  location: string;         // 地区/国籍
  introduction: string;     // 歌手简介
}
// 定义歌曲关系接口
interface SongRelation {
  id: number;         // 关系ID
  songId: number;     // 歌曲ID
  songListId: number; // 歌单ID
}
// 定义收藏结构
interface Collection {
  id: number;
  userId: number;
  type: number;
  songId: number;
  songListId: number | null;
  createTime: string;
}
