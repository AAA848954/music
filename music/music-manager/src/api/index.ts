import {get, getBaseURL, post} from './request'

const HttpManager = {
    // 获取图片信息
    attachImageUrl: (url:any) => `${getBaseURL()}${url}`,

    /*
    *  管理员 API
    */
    // 是否登录成功
    getLoginStatus: (username:any, password:any) => {
        const params = new URLSearchParams();
        params.append('name', username);
        params.append('password', password);
        return post(`admin/login/status`, params);
    },

    /*
    *  用户 API
    */
    // 返回所有用户
    getAllUser: () => get(`user`),
    // 返回指定ID的用户
    getUserOfId: (id:any) => get(`user/detail?id=${id}`),
    // 删除用户
    deleteUser: (id:any) => get(`user/delete?id=${id}`),

    /*
    *  收藏列表 API
    */
    // 返回的指定用户ID收藏列表
    getCollectionOfUser: (userId:any) => get(`collection/detail?userId=${userId}`),
    // 删除收藏的歌曲
    deleteCollection: (userId:any, songId:any) => get(`collection/delete?userId=${userId}&&songId=${songId}`),

    /*
    *  评论列表 API
    */
    // 获得指定歌曲ID的评论列表
    getCommentOfSongId: (songId:any) => get(`comment/song/detail?songId=${songId}`),
    // 获得指定歌单ID的评论列表
    getCommentOfSongListId: (songListId:any) => get(`comment/songList/detail?songListId=${songListId}`),
    // 删除评论
    deleteComment: (id:any) => get(`comment/delete?id=${id}`),

    /*
    *  歌手 API
    */
    // 返回所有歌手
    getAllSinger: () => get(`singer`),
    // 添加歌手
    setSinger: ({ name, sex, birth, location, introduction }) => {
        // 转换为 URLSearchParams 格式（表单数据）
        const params = new URLSearchParams();
        params.append('name', name );
        params.append('sex', sex);
        params.append('birth', birth);
        params.append('location', location);
        params.append('introduction', introduction);
        params.append('pic', '');
        return post(`singer/add`, params); // 传递 URLSearchParams
    },

    // 更新歌手信息
    updateSingerMsg: ({id, name, sex, birth, location, introduction, pic}) =>  {
        const params = new URLSearchParams();
        params.append('id', id);
        params.append('name', name );
        params.append('sex', sex);
        params.append('birth', birth);
        params.append('location', location);
        params.append('introduction', introduction);
        params.append('pic', pic);

        return post(`singer/update`, params);
    },
    // 删除歌手
    deleteSinger: (id:any) => get(`singer/delete?id=${id}`),

    /*
    *   歌曲 API
    */
    // 返回所有歌曲
    getAllSong: () => get(`song`),
    // 返回指定歌手ID的歌曲
    getSongOfSingerId: (id:any) => get(`song/singer/detail?singerId=${id}`),
    // 返回的指定用户ID收藏列表
    getSongOfId: (id:any) => get(`song/detail?id=${id}`),
    // 返回指定歌手名的歌曲
    getSongOfSingerName: (id:any) => get(`song/singerName/detail?name=${id}`),
    // 更新歌曲信息
    updateSongMsg: ({ id, singerId, name, introduction, lyric }) => {
        const params = new URLSearchParams();
        // 逐个添加参数，确保后端能通过 req.getParameter 获取
        params.append('id', String(id));
        params.append('singerId', String(singerId));
        params.append('name', String(name));
        params.append('introduction', String(introduction));
        params.append('lyric', String(lyric));
        return post(`song/update`, params); // 传递表单数据
    },
    updateSongUrl: (id:any) => `${getBaseURL()}/song/url/update?id=${id}`,
    updateSongImg: (id:any) => `${getBaseURL()}/song/img/update?id=${id}`,
    // 删除歌曲
    deleteSong: (id:any) => get(`song/delete?id=${id}`),

    /*
    *  歌单 API
    */
    // 添加歌单t
    setSongList: ({title, introduction, style}) => {
        const params = new URLSearchParams();
        params.append('title', title);
        params.append('introduction', introduction);
        params.append('style', style);
        params.append('pic', '');
        return  post(`songList/add`, params)
    },
    // 获取全部歌单
    getSongList: () => get(`songList`),
    // 更新歌单信息
    updateSongListMsg: ({id, title, introduction, style,pic}) => {
        const params = new URLSearchParams();
        params.append('id', id);
        params.append('title', title);
        params.append('introduction', introduction);
        params.append('style', style);
        params.append('pic', pic);
        return  post(`songList/update`, params)
    },

    // 删除歌单
    deleteSongList: (id:any) => get(`songList/delete?id=${id}`),

    /*
    *  歌单歌曲 API
    */
    // 给歌单添加歌曲
    setListSong: ({songId,songListId}) => {
        const params = new URLSearchParams();
        params.append('songId', songId);
        params.append('songListId', songListId);
        return post(`listSong/add`, params)
    },
    // 返回歌单里指定歌单ID的歌曲
    getListSongOfSongId: (songListId:any) => get(`listSong/detail?songListId=${songListId}`),
    // 删除歌单里的歌曲
    deleteListSong: (songId:any) => get(`listSong/delete?songId=${songId}`)

}

export {HttpManager}
