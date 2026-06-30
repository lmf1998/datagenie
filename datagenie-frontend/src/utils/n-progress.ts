import NProgress from 'nprogress'

NProgress.configure({
  minimum: 0.1,
  trickle: true,
  trickleSpeed: 100,
  easing: 'ease',
  speed: 200,
  showSpinner: false,
  parent: 'body'
})

export default NProgress
