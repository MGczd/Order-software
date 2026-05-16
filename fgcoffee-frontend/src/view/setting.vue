
html_content = '''<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>主页面</title>
    <script src="https://unpkg.com/vue@3/dist/vue.global.js"></script>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
        }

        #app {
            min-height: 100vh;
            display: flex;
            flex-direction: column;
        }

        /* 顶部导航栏 */
        .header {
            display: flex;
            justify-content: flex-end;
            padding: 20px 40px;
        }

        .login-btn {
            background: rgba(255, 255, 255, 0.95);
            border: none;
            padding: 12px 28px;
            border-radius: 25px;
            font-size: 15px;
            font-weight: 600;
            color: #667eea;
            cursor: pointer;
            transition: all 0.3s ease;
            box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
        }

        .login-btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
            background: #fff;
        }

        /* 主要内容区域 */
        .main-content {
            flex: 1;
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            padding: 40px;
        }

        .welcome-text {
            color: white;
            font-size: 42px;
            font-weight: 700;
            margin-bottom: 60px;
            text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
            letter-spacing: 2px;
        }

        /* 大按钮容器 */
        .action-buttons {
            display: flex;
            gap: 40px;
            flex-wrap: wrap;
            justify-content: center;
        }

        .big-btn {
            width: 220px;
            height: 220px;
            border: none;
            border-radius: 30px;
            font-size: 28px;
            font-weight: 700;
            cursor: pointer;
            transition: all 0.3s ease;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 15px;
            box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
        }

        .big-btn:hover {
            transform: translateY(-8px) scale(1.02);
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
        }

        .big-btn:active {
            transform: translateY(-2px);
        }

        .order-btn {
            background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
            color: white;
        }

        .checkout-btn {
            background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
            color: white;
        }

        /* 图标样式 */
        .icon {
            font-size: 60px;
        }

        /* 提示信息 */
        .toast {
            position: fixed;
            top: 50%;
            left: 50%;
            transform: translate(-50%, -50%);
            background: rgba(0, 0, 0, 0.85);
            color: white;
            padding: 20px 40px;
            border-radius: 12px;
            font-size: 18px;
            z-index: 1000;
            opacity: 0;
            visibility: hidden;
            transition: all 0.3s ease;
        }

        .toast.show {
            opacity: 1;
            visibility: visible;
        }

        /* 响应式 */
        @media (max-width: 600px) {
            .welcome-text {
                font-size: 28px;
                margin-bottom: 40px;
            }

            .big-btn {
                width: 160px;
                height: 160px;
                font-size: 22px;
            }

            .icon {
                font-size: 45px;
            }

            .action-buttons {
                gap: 25px;
            }
        }
    </style>
</head>
<body>
    <div id="app">
        <!-- 顶部登录按钮 -->
        <header class="header">
            <button class="login-btn" @click="handleLogin">
                {{ isLoggedIn ? '已登录' : '用户登录' }}
            </button>
        </header>

        <!-- 主要内容 -->
        <main class="main-content">
            <h1 class="welcome-text">{{ welcomeMessage }}</h1>

            <div class="action-buttons">
                <button class="big-btn order-btn" @click="handleOrder">
                    <span class="icon">🛒</span>
                    <span>下单</span>
                </button>

                <button class="big-btn checkout-btn" @click="handleCheckout">
                    <span class="icon">💳</span>
                    <span>结账</span>
                </button>
            </div>
        </main>

        <!-- 提示框 -->
        <div class="toast" :class="{ show: toastVisible }">
            {{ toastMessage }}
        </div>
    </div>

    <script>
        const { createApp } = Vue;

        createApp({
            data() {
                return {
                    isLoggedIn: false,
                    toastVisible: false,
                    toastMessage: ''
                }
            },
            computed: {
                welcomeMessage() {
                    return this.isLoggedIn ? '欢迎回来！' : '欢迎使用本系统';
                }
            },
            methods: {
                showToast(message) {
                    this.toastMessage = message;
                    this.toastVisible = true;
                    setTimeout(() => {
                        this.toastVisible = false;
                    }, 2000);
                },
                handleLogin() {
                    if (this.isLoggedIn) {
                        this.isLoggedIn = false;
                        this.showToast('已退出登录');
                    } else {
                        this.isLoggedIn = true;
                        this.showToast('登录成功！');
                    }
                },
                handleOrder() {
                    this.showToast('进入下单页面...');
                    // 这里可以添加路由跳转逻辑
                    // window.location.href = '/order';
                },
                handleCheckout() {
                    if (!this.isLoggedIn) {
                        this.showToast('请先登录！');
                        return;
                    }
                    this.showToast('进入结账页面...');
                    // 这里可以添加路由跳转逻辑
                    // window.location.href = '/checkout';
                }
            }
        }).mount('#app');
    </script>
</body>
</html>'''

# 保存文件
with open('/mnt/kimi/output/main_page.html', 'w', encoding='utf-8') as f:
    f.write(html_content)

print("✅ Vue 3主页面已创建完成！")
print("文件位置: /mnt/kimi/output/main_page.html")
