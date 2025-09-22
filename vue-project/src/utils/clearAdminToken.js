/**
 * 清除localStorage中的admin_token
 * 解决前台用户token混用问题
 */
function clearAdminToken() {
  try {
    // 清除admin_token
    localStorage.removeItem('admin_token');
    console.log('已清除admin_token');
    
    // 检查是否还有其他token
    const authToken = localStorage.getItem('auth_token');
    if (authToken) {
      console.log('保留auth_token:', authToken.substring(0, 20) + '...');
    } else {
      console.log('未找到auth_token，可能需要重新登录');
    }
    
    // 刷新页面以应用更改
    window.location.reload();
  } catch (error) {
    console.error('清除admin_token失败:', error);
  }
}

// 立即执行
clearAdminToken();