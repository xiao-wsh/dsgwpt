/**
 * common.js — Token 管理、Toast 提示、UI 状态。
 * 依赖 request.js（需先加载）。
 */
var TOKEN_KEY = 'ecommerce_token';
var USER_KEY = 'ecommerce_user';

// ---------- api 别名：对接 request.js ----------
var api = window.request;

// ---------- Token 管理 ----------

function getToken() {
    return localStorage.getItem(TOKEN_KEY);
}

function setToken(token) {
    localStorage.setItem(TOKEN_KEY, token);
}

function removeToken() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
}

function isLoggedIn() {
    return !!getToken();
}

function getUser() {
    try {
        var raw = localStorage.getItem(USER_KEY);
        return raw ? JSON.parse(raw) : null;
    } catch (e) {
        return null;
    }
}

function setUser(user) {
    localStorage.setItem(USER_KEY, JSON.stringify(user));
}

// ---------- UI ----------

function updateNavUI() {
    var loginLink = document.getElementById('loginLink');
    var userMenu = document.getElementById('userMenu');
    var usernameDisplay = document.getElementById('usernameDisplay');
    if (!loginLink || !userMenu) return;
    if (isLoggedIn()) {
        loginLink.style.display = 'none';
        userMenu.style.display = 'block';
        var user = getUser();
        if (usernameDisplay && user) usernameDisplay.textContent = user.username;
    } else {
        loginLink.style.display = 'block';
        userMenu.style.display = 'none';
    }
}

function logout() {
    removeToken();
    updateNavUI();
    window.location.href = '/';
}

function showToast(message, type) {
    type = type || 'success';
    var container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.style.cssText = 'position:fixed;top:80px;right:20px;z-index:9999;';
        document.body.appendChild(container);
    }
    var toast = document.createElement('div');
    toast.className = 'alert alert-' + type + ' alert-dismissible fade show';
    toast.style.minWidth = '280px';
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(function () { toast.remove(); }, 4000);
}

document.addEventListener('DOMContentLoaded', updateNavUI);
