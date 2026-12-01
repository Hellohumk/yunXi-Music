export default {
  state: {
    userId: "", // ID
    username: "", // 名字
    userPic: "", // 图片
    token: "" // 仅使用store管理token
  },
  getters: {
    userId: (state) => state.userId,
    username: (state) => state.username,
    userPic: (state) => state.userPic,
    isLogin: (state) => {
      return !!state.token; // 直接使用state中的token状态
    }
  },
  mutations: {
    setUserId: (state, userId) => {
      state.userId = userId;
    },
    setUsername: (state, username) => {
      state.username = username;
    },
    setUserPic: (state, userPic) => {
      state.userPic = userPic;
    },
    setToken: (state, token) => {
      // 仅使用store管理token状态
      state.token = token ? "true" : "";
    },
    clearToken: (state) => {
      state.token = ""; // 仅清除store中的token
    }
  },
};
