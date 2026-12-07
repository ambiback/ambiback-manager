/* AmbiBack UI loader for device pages. Generated at build time. */
(function () {
  var me = document.currentScript && document.currentScript.src
  var base = me ? me.replace(/device\.js(\?.*)?$/, '') : 'https://ambiback.github.io/ambiback-ui/'
  window.__AMBIBACK_SAME_ORIGIN__ = true
  if (!document.getElementById('root')) {
    var root = document.createElement('div')
    root.id = 'root'
    document.body.appendChild(root)
  }
  ["assets/index-TkIaPmYS.css"].forEach(function (href) {
    var l = document.createElement('link')
    l.rel = 'stylesheet'
    l.href = base + href
    document.head.appendChild(l)
  })
  var s = document.createElement('script')
  s.type = 'module'
  s.crossOrigin = 'anonymous'
  s.src = base + "assets/index-CX2uzrja.js"
  document.head.appendChild(s)
})()
