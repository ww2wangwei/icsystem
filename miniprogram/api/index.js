/**
 * API接口统一导出
 */

const auth = require('./auth')
const news = require('./news')
const schools = require('./schools')
const companies = require('./companies')
const students = require('./students')
const consultation = require('./consultation')
const alliance = require('./alliance')
const publicApi = require('./public')

module.exports = {
  auth,
  news,
  schools,
  companies,
  students,
  consultation,
  alliance,
  public: publicApi
}