import request from '../request';



// 图形验证码响应接口
interface GraphicCaptchaResponse {
  token: string;
  imageData: string;
  expireTime: number;
  width: number;
  height: number;
}

// 图形验证码验证请求接口
interface GraphicVerifyRequest {
  token: string;
  code: string;
}

// 图形验证码验证响应接口
interface GraphicVerifyResponse {
  success: boolean;
  verifyToken?: string;
  message: string;
  remainingRetries?: number;
}

/**
 * 图形验证码API
 */
export default {

  /**
   * 生成图形验证码
   * @returns 图形验证码数据
   */
  generateGraphicCaptcha(): Promise<GraphicCaptchaResponse> {
    return request.get('/captcha/graphic/generate');
  },

  /**
   * 验证图形验证码
   * @param data 验证请求数据
   * @returns 验证结果
   */
  verifyGraphicCaptcha(data: GraphicVerifyRequest): Promise<GraphicVerifyResponse> {
    return request.post('/captcha/graphic/verify', data);
  }
};

// 导出类型
export type {
  GraphicCaptchaResponse,
  GraphicVerifyRequest,
  GraphicVerifyResponse
};