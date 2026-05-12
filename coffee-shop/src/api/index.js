import goodsApi from './goods'
import orderApi from './order'
import couponApi from './coupon'
import storeApi from './store'
import activityApi from './activity'
import userApi from './user'
import employeeApi from './employee'
import stockApi from './stock'
import formulaApi from './formula'
import statisticsApi from './statistics'
import memberApi from './member'

export const api = {
  goods: goodsApi,
  order: orderApi,
  coupon: couponApi,
  store: storeApi,
  activity: activityApi,
  user: userApi,
  employee: employeeApi,
  stock: stockApi,
  formula: formulaApi,
  statistics: statisticsApi,
  member: memberApi
}

export default api
