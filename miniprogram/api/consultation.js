/**
 * 在线咨询相关API
 */
const request = require('../utils/request')

/**
 * 创建咨询会话
 * @param {Object} data 会话数据
 * @param {string} data.userName 用户名称
 * @param {Object} data.userInfo 用户信息
 * @returns {Promise} 会话信息
 */
function createChatSession(data) {
  return request.post('/consultation/session/create', data, {
    showLoading: true,
    showError: true
  })
}

/**
 * 发送消息
 * @param {Object} data 消息数据
 * @param {string} data.sessionId 会话ID
 * @param {string} data.content 消息内容
 * @param {string} data.type 消息类型
 * @param {string} data.fileUrl 文件URL
 * @param {string} data.fileName 文件名
 * @returns {Promise} 消息信息
 */
function sendMessage(data) {
  return request.post('/consultation/message/send', data, {
    showError: true
  })
}

/**
 * 获取聊天历史
 * @param {Object} params 查询参数
 * @param {string} params.sessionId 会话ID
 * @param {number} params.page 页码
 * @param {number} params.size 每页数量
 * @returns {Promise} 消息列表
 */
function getChatHistory(params) {
  return request.get('/consultation/message/history', params, {
    showLoading: true,
    showError: true
  })
}

/**
 * 结束会话
 * @param {Object} data 会话数据
 * @param {string} data.sessionId 会话ID
 * @returns {Promise} 操作结果
 */
function endChatSession(data) {
  return request.post('/consultation/session/end', data, {
    showLoading: true,
    showError: true
  })
}

/**
 * 上传聊天文件
 * @param {string} filePath 文件路径
 * @param {string} sessionId 会话ID
 * @returns {Promise} 上传结果
 */
function uploadChatFile(filePath, sessionId) {
  return request.upload('/consultation/file/upload', filePath, 'file', {
    sessionId
  }, {
    showLoading: true,
    showError: true
  })
}

/**
 * 获取客服状态
 * @returns {Promise} 客服状态
 */
function getServiceStatus() {
  return request.get('/consultation/service/status', {}, {
    showError: true
  })
}

/**
 * 获取用户会话列表
 * @returns {Promise} 会话列表
 */
function getUserSessions() {
  return request.get('/consultation/sessions', {}, {
    showLoading: true,
    showError: true
  })
}

module.exports = {
  createChatSession,
  sendMessage,
  getChatHistory,
  endChatSession,
  uploadChatFile,
  getServiceStatus,
  getUserSessions
}