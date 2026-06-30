---
trigger: manual
alwaysApply: false
---
# utils模块文件列表

**前端工具使用规则**：优先选用 `Lodash` 库中提供的成熟方法；若 `Lodash` 未提供对应功能，再使用项目 `utils` 目录下自研的工具方法。


## `/src/utils/format.ts`

```ts
/**
 * 身份证号脱敏格式化
 * @param idCard 身份证号
 * @returns 脱敏后的身份证号 (如: 110101********1234)
 */
export const formatIdCard = (idCard: string): string => {
  if (!idCard || idCard.length !== 18) return idCard;
  return idCard.replace(/^(\d{6})(\d{8})(\d{4})$/, '$1********$3');
};

/**
 * 手机号脱敏格式化
 * @param mobile 手机号
 * @returns 脱敏后的手机号 (如: 138****1234)
 */
export const formatMobile = (mobile: string): string => {
  if (!mobile || !/^\d{11}$/.test(mobile)) return mobile;
  return mobile.replace(/^(\d{3})(\d{4})(\d{4})$/, '$1****$3');
};

/**
 * 银行卡号脱敏格式化
 * @param bankCard 银行卡号
 * @param separator 分隔符 默认空格
 * @returns 脱敏并分段的银行卡号 (如: 6226 **** **** **** 1234)
 */
export const formatBankCard = (bankCard: string, separator: string = ' '): string => {
  if (!bankCard) return bankCard;
  // 先去除所有非数字字符
  const pureNumber = bankCard.replace(/\D/g, '');
  // 保留前4位和后4位，中间脱敏
  if (pureNumber.length <= 8) return pureNumber;
  
  const prefix = pureNumber.slice(0, 4);
  const suffix = pureNumber.slice(-4);
  const mask = '*'.repeat(pureNumber.length - 8);
  
  // 分段显示（每4位一组）
  return `${prefix}${separator}${mask.replace(/(.{4})/g, `$1${separator}`).trim()}${separator}${suffix}`;
};

/**
 * 金额格式化（保留2位小数，千分位分隔）
 * @param amount 金额数字/字符串
 * @param symbol 货币符号 默认空
 * @returns 格式化后的金额 (如: ¥1,234.56)
 */
export const formatAmount = (amount: number | string, symbol: string = ''): string => {
  if (amount === null || amount === undefined) return `${symbol}0.00`;
  
  // 转换为数字
  const num = typeof amount === 'string' ? parseFloat(amount) : amount;
  if (isNaN(num)) return `${symbol}0.00`;
  
  // 保留2位小数并添加千分位
  return `${symbol}${num.toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')}`;
};

/**
 * 金额脱敏（隐藏整数部分，仅保留小数）
 * @param amount 金额
 * @returns 脱敏后的金额 (如: ****.56)
 */
export const maskAmount = (amount: number | string): string => {
  const formatted = formatAmount(amount);
  const [integerPart, decimalPart] = formatted.split('.');
  return `****.${decimalPart || '00'}`;
};
```

## `/src/utils/validate.ts`

```ts
/**
 * 校验身份证号（18位）
 * @param idCard 身份证号
 * @returns true-合法 false-非法
 */
export const validateIdCard = (idCard: string): boolean => {
  if (!idCard || idCard.length !== 18) return false;
  
  // 基本格式校验
  const idCardReg = /^[1-9]\d{5}(19|20)\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$/;
  if (!idCardReg.test(idCard)) return false;
  
  // 校验码验证（简易版，完整版可扩展）
  const checkCode = idCard.slice(-1).toUpperCase();
  const factor = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2];
  const checkCodeMap = ['1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'];
  let sum = 0;
  
  for (let i = 0; i < 17; i++) {
    sum += parseInt(idCard[i]) * factor[i];
  }
  
  const mod = sum % 11;
  return checkCodeMap[mod] === checkCode;
};

/**
 * 校验手机号
 * @param mobile 手机号
 * @returns true-合法 false-非法
 */
export const validateMobile = (mobile: string): boolean => {
  if (!mobile) return false;
  const mobileReg = /^1[3-9]\d{9}$/;
  return mobileReg.test(mobile);
};

/**
 * 校验银行卡号（Luhn算法）
 * @param bankCard 银行卡号
 * @returns true-合法 false-非法
 */
export const validateBankCard = (bankCard: string): boolean => {
  if (!bankCard) return false;
  
  // 去除所有非数字字符
  const pureNumber = bankCard.replace(/\D/g, '');
  if (pureNumber.length < 13 || pureNumber.length > 19) return false;
  
  // Luhn算法校验
  let sum = 0;
  let isEven = false;
  
  for (let i = pureNumber.length - 1; i >= 0; i--) {
    let digit = parseInt(pureNumber[i]);
    
    if (isEven) {
      digit *= 2;
      if (digit > 9) {
        digit -= 9;
      }
    }
    
    sum += digit;
    isEven = !isEven;
  }
  
  return sum % 10 === 0;
};

/**
 * 校验金额
 * @param amount 金额
 * @param min 最小金额 默认0
 * @param max 最大金额 默认Infinity
 * @returns true-合法 false-非法
 */
export const validateAmount = (
  amount: number | string,
  min: number = 0,
  max: number = Infinity
): boolean => {
  if (amount === null || amount === undefined) return false;
  
  // 转换为数字
  const num = typeof amount === 'string' ? parseFloat(amount) : amount;
  
  // 检查是否为有效数字
  if (isNaN(num) || !isFinite(num)) return false;
  
  // 检查小数位数（金融场景最多2位）
  const decimalPart = num.toString().split('.')[1] || '';
  if (decimalPart.length > 2) return false;
  
  // 检查金额范围
  return num >= min && num <= max;
};

/**
 * 批量校验
 * @param validations 校验数组 [{value: 值, validator: 校验函数, message: 错误信息}]
 * @returns {pass: boolean, message: string} 校验结果
 */
export const batchValidate = (validations: Array<{
  value: any;
  validator: (val: any) => boolean;
  message: string;
}>) => {
  for (const item of validations) {
    if (!item.validator(item.value)) {
      return { pass: false, message: item.message };
    }
  }
  return { pass: true, message: '' };
};
```

## `/src/utils/constant.ts`

```ts
export const REQUEST_TIMEOUT = 10 * 60 * 1000;

/**
 * LocalStorage键
 */
export enum LocalStorageKey {
    TOKEN = "token",
}

/**
 * SessionStorage键
 */
export enum SessionStorageKey {
  	TOKEN = "token",
    PRE_ROUTE = "pre-route",
}

/**
 * 业务响应码
 */
export const BUSINESS_CODE = {
  // 通用成功
  SUCCESS: '000000',
  // 通用失败
  FAIL: '999999',
  // 系统错误
  SYSTEM_ERROR: '100001',
  PARAM_ERROR: '100002',
  // 权限相关
  TOKEN_EXPIRED: '200001',
  TOKEN_INVALID: '200002',
  NO_PERMISSION: '200003',
  USER_NOT_LOGIN: '200004',
  // 金融业务相关
  ID_CARD_INVALID: '300001',
  MOBILE_INVALID: '300002',
  BANK_CARD_INVALID: '300003',
  AMOUNT_INVALID: '300004',
  AMOUNT_INSUFFICIENT: '300005',
  BANK_CARD_BIND_ERROR: '300006',
  PAYMENT_FAILED: '300007',
  // 风控相关
  RISK_CONTROL_CHECK_FAIL: '400001',
  FREQUENCY_LIMIT: '400002',
  AMOUNT_LIMIT: '400003',
} as const;

/**
 * 业务响应码对应的提示信息
 */
export const BUSINESS_MESSAGE = {
  [BUSINESS_CODE.SUCCESS]: '操作成功',
  [BUSINESS_CODE.FAIL]: '操作失败',
  [BUSINESS_CODE.SYSTEM_ERROR]: '系统异常，请稍后重试',
  [BUSINESS_CODE.PARAM_ERROR]: '参数格式错误',
  [BUSINESS_CODE.TOKEN_EXPIRED]: '登录已过期，请重新登录',
  [BUSINESS_CODE.TOKEN_INVALID]: '无效的登录凭证',
  [BUSINESS_CODE.NO_PERMISSION]: '暂无操作权限',
  [BUSINESS_CODE.USER_NOT_LOGIN]: '请先登录',
  [BUSINESS_CODE.ID_CARD_INVALID]: '身份证号格式错误',
  [BUSINESS_CODE.MOBILE_INVALID]: '手机号格式错误',
  [BUSINESS_CODE.BANK_CARD_INVALID]: '银行卡号格式错误',
  [BUSINESS_CODE.AMOUNT_INVALID]: '金额格式错误',
  [BUSINESS_CODE.AMOUNT_INSUFFICIENT]: '余额不足',
  [BUSINESS_CODE.BANK_CARD_BIND_ERROR]: '银行卡绑定失败',
  [BUSINESS_CODE.PAYMENT_FAILED]: '支付失败',
  [BUSINESS_CODE.RISK_CONTROL_CHECK_FAIL]: '风控校验失败',
  [BUSINESS_CODE.FREQUENCY_LIMIT]: '操作频率超限，请稍后重试',
  [BUSINESS_CODE.AMOUNT_LIMIT]: '交易金额超出限制',
} as const;

```


## `/src/utils/client.ts`

```ts
const getClientInfo = () => {
    // @ts-ignore 忽略 userAgentData 类型提示
    return Bowser.parse(window.navigator.userAgent, navigator.userAgentData);
}

export const isMobile = () => getClientInfo().platform.type === "mobile";

export const isDesktop = () => getClientInfo().platform.type === "desktop";

export const isBot = () => new MobileDetect(navigator.userAgent).is('bot');
```

## `/src/utils/dom.ts`

```ts
export const wait4Element = (elementId: string) => {
    return new Promise(resolve => {
        const element = document.getElementById(elementId);
        if (element) {
            return resolve(element);
        }
        const observer = new MutationObserver(() => {
            const element = document.getElementById(elementId);
            if (element) {
                observer.disconnect();
                resolve(element);
            }
        });
        observer.observe(document.body, {
            childList: true,
            subtree: true
        });
    });
};
```

## `/src/utils/download.ts`

```ts
export const downloadUrl = (url: string, filename: string) => {
    const a = document.createElement('a')
    a.style.display = 'none'
    a.href = url
    a.download = filename; // a.setAttribute(...)
    document.body.appendChild(a)
    a.click() //执行下载
    setTimeout(() => {
        document.body.removeChild(a) //释放标签
    }, 3000)
}

export const downloadBlob = (blob: Blob, filename: string) => {
    const url = URL.createObjectURL(blob)
    downloadUrl(url, filename)
    setTimeout(() => {
        URL.revokeObjectURL(url); // 释放url
    }, 3000)
}

export const downloadText = (text: string, filename: string, type: string='text/plain') => {
    const blob = new Blob([text], { type: type })
    downloadBlob(blob, filename)
}
```

## `/src/utils/file.ts`

```ts
export const getFileExtension = (file: File) => {
    const fileName = file.name;

    const dotIndex = fileName.lastIndexOf('.');

    if (dotIndex > 0) {
        // 找到了点，并且点不在第一个位置索引
        return fileName.substring(dotIndex + 1);
    } else {
        // 没有找到点
        return '';
    }
}
```

## `/src/utils/http.ts`

```ts
export const getFirstParam = (param: string[] | string) => {
    if (Array.isArray(param)) {
        return param[0];
    } else {
        return param;
    }
}
```

## `/src/utils/image.ts`

```ts
export const setMaxWidthToNaturalWidth = (className: string) => {
    const imgs = document.querySelectorAll<HTMLImageElement>(`${className} img`);
    imgs.forEach(img => {
        if (img.complete && img.naturalHeight !== 0) {
            img.style.maxWidth = `${img.naturalWidth}px`;
        } else {
            img.addEventListener('load', () => {
                img.style.maxWidth = `${img.naturalWidth}px`;
            })
        }
    })
}

export const convertImgToBase64 = (img: HTMLImageElement) => {
    const canvas = document.createElement('canvas');
    const ctx = canvas.getContext('2d') as CanvasRenderingContext2D;
    // 设置canvas尺寸与图片相同
    canvas.width = img.naturalWidth;
    canvas.height = img.naturalHeight;
    // 绘制图片到canvas
    ctx.drawImage(img, 0, 0);
    // 转换为Base64
    return canvas.toDataURL('image/png');
}

export const createImageFromFile = (file: File) => {
    return new Promise((resolve, reject) => {
        if (!file.type.startsWith('image/')) {
            return reject(new Error('请选择图片文件'));
        }
        createImageFromBlob(file)
            .then((image) => {
                const img = image as HTMLImageElement;
                img.alt = file.name;
                resolve(img);
            })
            .catch(error => reject(error));
    });
}

export const createImageFromBlob = (blob: Blob) => {
    return new Promise((resolve, reject) => {
        const objectUrl = URL.createObjectURL(blob);
        const image = new Image();
        image.src = objectUrl;

        image.onload = () => {
            URL.revokeObjectURL(objectUrl);
            resolve(image);
        };
        image.onerror = () => {
            URL.revokeObjectURL(objectUrl);
            reject(new Error('图片加载失败'));
        };
    });
}

export const isSupportWebp = () => {
    return !![].map && document.createElement('canvas').toDataURL('image/webp').indexOf('data:image/webp') == 0;
}

export const convertBlobToUrl = (blob: Blob) => {
    return URL.createObjectURL(blob);
}

export const convertBlobToBase64 = (blob: Blob) => {
    return new Promise((resolve, reject) => {
        const reader = new FileReader();
        reader.onload = () => resolve(reader.result);
        reader.onerror = reject;
        reader.readAsDataURL(blob);
    });
}
```

## `/src/utils/n-progress.ts`

```ts
import NProgress from "nprogress";

NProgress.configure({
    minimum: 0.1,     // 初始最小百分比
    trickle: true,     // 是否自动递增
    trickleSpeed: 100, // 递增速度(ms)
    easing: 'ease',    // 动画曲线
    speed: 200,        // 动画速度(ms)
    showSpinner: false, // 是否显示旋转图标
    parent: 'body'     // 父容器
});

export default NProgress;
```