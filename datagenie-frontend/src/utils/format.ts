/**
 * 金额格式化（保留2位小数，千分位分隔）
 * @param amount 金额数字/字符串
 * @param symbol 货币符号 默认空
 * @returns 格式化后的金额 (如: ¥1,234.56)
 */
export const formatAmount = (amount: number | string, symbol: string = ''): string => {
  if (amount === null || amount === undefined) return `${symbol}0.00`
  const num = typeof amount === 'string' ? parseFloat(amount) : amount
  if (isNaN(num)) return `${symbol}0.00`
  return `${symbol}${num.toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')}`
}

/**
 * 金额脱敏（隐藏整数部分，仅保留小数）
 * @param amount 金额
 * @returns 脱敏后的金额 (如: ****.56)
 */
export const maskAmount = (amount: number | string): string => {
  const formatted = formatAmount(amount)
  const [_, decimalPart] = formatted.split('.')
  return `****.${decimalPart || '00'}`
}
