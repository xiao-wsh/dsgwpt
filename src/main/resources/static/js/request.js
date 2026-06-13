/**
 * request.js — 独立异步请求工具
 * =================================
 * 功能：统一封装 HTTP 请求，支持 JWT 认证、分页、Mock 数据切换。
 *
 * 用法：
 *   request.get('/api/v1/products', { page: 0, size: 12 })
 *   request.post('/api/v1/auth/login', { username, password })
 *
 * Mock 模式：
 *   设置 window.USE_MOCK = true 即可切换为 Mock 数据。
 */

(function (global) {
    'use strict';

    // ==================== 配置 ====================

    var CONFIG = {
        baseURL: '',
        timeout: 10000,
        tokenKey: 'ecommerce_token',
        // 是否启用 Mock（通过 window.USE_MOCK 控制）
        mockEnabled: false
    };

    // ==================== Token 管理 ====================

    function getToken() {
        return localStorage.getItem(CONFIG.tokenKey);
    }

    // ==================== URL 构建 ====================

    function buildURL(path, params) {
        var url = CONFIG.baseURL + path;
        if (params) {
            var parts = [];
            Object.keys(params).forEach(function (key) {
                var val = params[key];
                if (val !== null && val !== undefined && val !== '') {
                    parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(val));
                }
            });
            if (parts.length > 0) {
                url += '?' + parts.join('&');
            }
        }
        return url;
    }

    // ==================== 核心请求 ====================

    function request(method, path, data, options) {
        options = options || {};
        CONFIG.mockEnabled = !!global.USE_MOCK;

        // Mock 模式：返回模拟数据
        if (CONFIG.mockEnabled) {
            return mockRequest(method, path, data);
        }

        var url = buildURL(path, method === 'GET' ? data : null);
        var headers = { 'Content-Type': 'application/json' };
        var token = getToken();
        if (token) {
            headers['Authorization'] = 'Bearer ' + token;
        }

        var fetchOptions = {
            method: method,
            headers: headers
        };

        if (method !== 'GET' && data) {
            fetchOptions.body = JSON.stringify(data);
        }

        return new Promise(function (resolve, reject) {
            var timer = setTimeout(function () {
                reject(new Error('请求超时'));
            }, CONFIG.timeout);

            fetch(url, fetchOptions)
                .then(function (resp) {
                    clearTimeout(timer);
                    if (!resp.ok && resp.status !== 400) {
                        throw new Error('HTTP ' + resp.status);
                    }
                    return resp.json();
                })
                .then(function (result) {
                    if (result.code !== 200) {
                        throw new Error(result.message || '请求失败');
                    }
                    resolve(result);
                })
                .catch(function (err) {
                    reject(err);
                });
        });
    }

    // ==================== 公开方法 ====================

    var api = {
        /**
         * GET 请求。
         * @param {string} path   - 路径，如 '/api/v1/products'
         * @param {object} params - 查询参数
         * @returns {Promise}
         */
        get: function (path, params) {
            return request('GET', path, params || {});
        },

        /**
         * POST 请求。
         */
        post: function (path, data) {
            return request('POST', path, data || {});
        },

        /**
         * PUT 请求。
         */
        put: function (path, data) {
            return request('PUT', path, data || {});
        },

        /**
         * DELETE 请求。
         */
        del: function (path) {
            return request('DELETE', path);
        },

        /**
         * 分页查询快捷方法。
         * @param {string}   path     - API 路径
         * @param {number}   page     - 页码（0-based）
         * @param {number}   size     - 每页数量
         * @param {object}   filters  - 额外筛选参数
         * @returns {Promise<{content, page, size, totalElements, totalPages}>}
         */
        page: function (path, page, size, filters) {
            var params = Object.assign({ page: page, size: size }, filters || {});
            return request('GET', path, params).then(function (res) {
                return res.data;
            });
        }
    };

    // ==================== Mock 数据 ====================

    var MOCK_PRODUCTS = [];
    var MOCK_CATEGORIES = ['电子产品', '办公家具', '图书', '服装', '户外运动', '生活用品', '个人护理', '厨房家电'];

    // 生成 50 条 Mock 商品
    (function initMockData() {
        var names = [
            '机械键盘 RGB', '无线蓝牙耳机', '4K 显示器', '人体工学椅', 'Java 编程思想',
            '不锈钢保温杯', 'Type-C 扩展坞', '纯棉 T 恤', '蓝牙音箱', '速开帐篷',
            '电动牙刷', '空气炸锅', '智能手表', '无线鼠标', '移动电源',
            '桌面台灯', '帆布背包', '运动跑鞋', '防晒霜 SPF50', '折叠雨伞',
            '咖啡豆 500g', '瑜伽垫', '机械硬盘 2TB', 'USB 集线器', '桌面风扇',
            '护颈枕', '蛋白粉', '登山杖', '电子书阅读器', '无线充电板',
            '钢笔礼盒', '保温饭盒', '数据线 1m', '笔记本支架', '除湿盒',
            '行李箱 24寸', '玻璃杯套装', '路由器 AX3000', '录音笔', '体重秤',
            '加湿器', '电热水壶', '扫地机器人', '投影仪', '机械手表',
            '游戏手柄', '头戴式耳机', '墨镜', '剃须刀', '香薰机'
        ];
        for (var i = 0; i < 50; i++) {
            var cat = MOCK_CATEGORIES[i % MOCK_CATEGORIES.length];
            MOCK_PRODUCTS.push({
                id: i + 1,
                name: names[i] + ' Pro',
                description: '高品质 ' + cat + '，物超所值',
                price: (Math.floor(Math.random() * 500) + 29).toFixed(2),
                stock: Math.floor(Math.random() * 500) + 10,
                category: cat,
                imageUrl: null,
                status: 'ON_SALE'
            });
        }
    })();

    function mockRequest(method, path, data) {
        return new Promise(function (resolve) {
            setTimeout(function () {
                // 商品列表（分页 + 筛选）
                if (path === '/api/v1/products' && method === 'GET') {
                    var page = parseInt(data.page) || 0;
                    var size = parseInt(data.size) || 12;
                    var keyword = data.keyword || '';
                    var category = data.category || '';

                    var filtered = MOCK_PRODUCTS.filter(function (p) {
                        if (keyword && p.name.indexOf(keyword) === -1 && p.description.indexOf(keyword) === -1) return false;
                        if (category && p.category !== category) return false;
                        return true;
                    });

                    var totalElements = filtered.length;
                    var totalPages = Math.ceil(totalElements / size);
                    var start = page * size;
                    var content = filtered.slice(start, start + size);

                    resolve({
                        code: 200,
                        message: 'success',
                        data: {
                            content: content,
                            page: page,
                            size: size,
                            totalElements: totalElements,
                            totalPages: totalPages
                        }
                    });
                    return;
                }

                // 登录
                if (path === '/api/v1/auth/login' && method === 'POST') {
                    resolve({
                        code: 200,
                        message: 'success',
                        data: { token: 'mock_token_' + Date.now() }
                    });
                    return;
                }

                resolve({ code: 200, message: 'success', data: null });
            }, 200 + Math.random() * 300); // 模拟网络延迟 200-500ms
        });
    }

    // ==================== 暴露到全局 ====================

    global.request = api;

})(window);
