function showMessage(type, message) {
    var messageDiv = $('<div class="message message-' + type + '">' + message + '</div>');
    $('body').append(messageDiv);
    
    setTimeout(function() {
        messageDiv.fadeOut(500, function() {
            $(this).remove();
        });
    }, 3000);
}

function formatDate(date) {
    if (!date) return '';
    var d = new Date(date);
    var year = d.getFullYear();
    var month = String(d.getMonth() + 1).padStart(2, '0');
    var day = String(d.getDate()).padStart(2, '0');
    return year + '-' + month + '-' + day;
}

function formatDateTime(datetime) {
    if (!datetime) return '';
    var d = new Date(datetime);
    var year = d.getFullYear();
    var month = String(d.getMonth() + 1).padStart(2, '0');
    var day = String(d.getDate()).padStart(2, '0');
    var hours = String(d.getHours()).padStart(2, '0');
    var minutes = String(d.getMinutes()).padStart(2, '0');
    var seconds = String(d.getSeconds()).padStart(2, '0');
    return year + '-' + month + '-' + day + ' ' + hours + ':' + minutes + ':' + seconds;
}

function getToday() {
    var today = new Date();
    var year = today.getFullYear();
    var month = String(today.getMonth() + 1).padStart(2, '0');
    var day = String(today.getDate()).padStart(2, '0');
    return year + '-' + month + '-' + day;
}

function getWeekDayName(dayOfWeek) {
    var days = ['', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六', '星期日'];
    return days[dayOfWeek] || '';
}

function getStatusText(status) {
    var statusMap = {
        1: '正常',
        0: '禁用/离职',
        2: '已满'
    };
    return statusMap[status] || '未知';
}

function getAppointmentStatusText(status) {
    var statusMap = {
        1: '已预约',
        2: '已签到',
        3: '已取消',
        4: '已完成'
    };
    return statusMap[status] || '未知';
}

function getVehicleStatusText(status) {
    var statusMap = {
        1: '可用',
        0: '维修中',
        2: '报废'
    };
    return statusMap[status] || '未知';
}

function confirmAction(message) {
    return confirm(message);
}

function isNullOrEmpty(str) {
    return str === null || str === undefined || str === '';
}

function validatePhone(phone) {
    var phoneRegex = /^1[3-9]\d{9}$/;
    return phoneRegex.test(phone);
}

function validateIdCard(idCard) {
    var idCardRegex = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/;
    return idCardRegex.test(idCard);
}

function showLoading() {
    var loadingDiv = $('<div id="loading" style="position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(255,255,255,0.8); z-index: 9999; display: flex; justify-content: center; align-items: center;"><div style="text-align: center;"><div style="width: 40px; height: 40px; border: 4px solid #f3f3f3; border-top: 4px solid #667eea; border-radius: 50%; animation: spin 1s linear infinite; margin: 0 auto 10px;"></div><div>加载中...</div></div></div>');
    $('body').append(loadingDiv);
}

function hideLoading() {
    $('#loading').remove();
}

$(document).ajaxStart(function() {
});

$(document).ajaxComplete(function(event, xhr, settings) {
    if (xhr.status === 401) {
        showMessage('error', '请先登录');
    } else if (xhr.status === 403) {
        showMessage('error', '权限不足');
    } else if (xhr.status === 500) {
        showMessage('error', '服务器错误');
    }
});

$(document).ajaxError(function(event, xhr, settings, thrownError) {
    console.error('AJAX Error:', thrownError);
});
