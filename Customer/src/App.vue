<script>
export default {
  onLaunch: function() {
    console.log('App Launch')
  },
  onShow: function() {
    console.log('App Show')
  },
  onHide: function() {
    console.log('App Hide')
  }
}
</script>

<style lang="scss">
page {
  background-color: #F7F8FA;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.coffee-theme {
  --primary-color: #8B5A2B;
  --primary-light: #D4A574;
  --secondary-color: #F5E6D3;
  --text-primary: #3D2314;
  --text-secondary: #6B4F3B;
  --text-hint: #A08060;
  --bg-color: #FFFBF7;
  --card-bg: #FFFFFF;
}

.flex {
  display: flex;
}

.flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

.flex-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.text-primary {
  color: #8B5A2B;
}

.text-secondary {
  color: #999999;
}

.price-text {
  color: #E64340;
  font-weight: bold;
}

.safe-area-bottom {
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}

.coffee-btn {
  background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
  border-radius: 24px;
  border: none;
  color: #FFFFFF;
}
</style>
