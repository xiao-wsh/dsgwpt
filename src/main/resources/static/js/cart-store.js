/**
 * cart-store.js — Pinia 购物车全局状态
 * =====================================
 * 依赖：Vue 3 CDN、Pinia CDN、request.js、common.js
 *
 * 用法：
 *   // 在页面中初始化
 *   var pinia = Pinia.createPinia();
 *   window.cartStore.initPinia(pinia);
 *   var store = window.cartStore.getCartStore();
 *   store.fetchCart().then(...);
 *
 *   // Vue app 中使用
 *   app.use(pinia);
 *   // setup() { var cartStore = window.cartStore.getCartStore(); ... }
 */

(function (global) {
    'use strict';

    var piniaInstance = null;

    /**
     * 初始化 Pinia 实例（每页调用一次）。
     * @param {Pinia} pinia - Pinia.createPinia() 的返回值
     */
    function initPinia(pinia) {
        piniaInstance = pinia;
    }

    /**
     * 定义购物车 Store。
     * @returns {Function} useCartStore
     */
    function defineCartStore() {
        return Pinia.defineStore('cart', function () {
            // ==================== State ====================
            var items = Vue.ref([]);
            var loading = Vue.ref(false);

            // ==================== Getters ====================
            var totalPrice = Vue.computed(function () {
                return items.value.reduce(function (sum, item) {
                    return sum + (item.product.price * item.quantity);
                }, 0);
            });

            var totalCount = Vue.computed(function () {
                return items.value.reduce(function (sum, item) {
                    return sum + item.quantity;
                }, 0);
            });

            var isEmpty = Vue.computed(function () {
                return items.value.length === 0;
            });

            // ==================== Actions ====================
            function fetchCart() {
                loading.value = true;
                return window.request.get('/api/v1/cart')
                    .then(function (res) {
                        items.value = res.data || [];
                        return items.value;
                    })
                    .catch(function (err) {
                        showToast(err.message || '加载购物车失败', 'danger');
                        throw err;
                    })
                    .finally(function () {
                        loading.value = false;
                    });
            }

            function addToCart(productId, quantity) {
                quantity = quantity || 1;
                loading.value = true;
                return window.request.post('/api/v1/cart', {
                    productId: productId,
                    quantity: quantity
                })
                    .then(function () {
                        return fetchCart();
                    })
                    .catch(function (err) {
                        showToast(err.message || '添加失败', 'danger');
                        throw err;
                    })
                    .finally(function () {
                        loading.value = false;
                    });
            }

            function updateQuantity(cartItemId, quantity) {
                // 数量 ≤ 0 时删除
                if (quantity <= 0) {
                    return removeItem(cartItemId);
                }
                loading.value = true;
                return window.request.put('/api/v1/cart/' + cartItemId, {
                    quantity: quantity
                })
                    .then(function () {
                        return fetchCart();
                    })
                    .catch(function (err) {
                        showToast(err.message || '更新失败', 'danger');
                        throw err;
                    })
                    .finally(function () {
                        loading.value = false;
                    });
            }

            function removeItem(cartItemId) {
                loading.value = true;
                return window.request.del('/api/v1/cart/' + cartItemId)
                    .then(function () {
                        return fetchCart();
                    })
                    .catch(function (err) {
                        showToast(err.message || '删除失败', 'danger');
                        throw err;
                    })
                    .finally(function () {
                        loading.value = false;
                    });
            }

            function clearCart() {
                loading.value = true;
                return window.request.del('/api/v1/cart')
                    .then(function () {
                        items.value = [];
                        showToast('购物车已清空');
                        return items.value;
                    })
                    .catch(function (err) {
                        showToast(err.message || '清空失败', 'danger');
                        throw err;
                    })
                    .finally(function () {
                        loading.value = false;
                    });
            }

            return {
                items: items,
                loading: loading,
                totalPrice: totalPrice,
                totalCount: totalCount,
                isEmpty: isEmpty,
                fetchCart: fetchCart,
                addToCart: addToCart,
                updateQuantity: updateQuantity,
                removeItem: removeItem,
                clearCart: clearCart
            };
        });
    }

    /**
     * 获取 Store 实例（可在 Vue 组件外使用）。
     * 必须先调用 initPinia()。
     * @returns {Store} Pinia store 实例
     */
    function getCartStore() {
        if (!piniaInstance) {
            throw new Error('Pinia 未初始化，请先调用 initPinia(pinia)');
        }
        var useCartStore = defineCartStore();
        return useCartStore(piniaInstance);
    }

    // ==================== 暴露到全局 ====================
    global.cartStore = {
        initPinia: initPinia,
        defineCartStore: defineCartStore,
        getCartStore: getCartStore
    };

})(window);
