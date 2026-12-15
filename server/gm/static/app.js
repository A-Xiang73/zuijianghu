/* 醉江湖 GM 后台 · 原生 ES6 单页应用（零第三方依赖） */
(function () {
  "use strict";

  const $ = (sel, root) => (root || document).querySelector(sel);
  const $$ = (sel, root) => Array.from((root || document).querySelectorAll(sel));
  const TOKEN_KEY = "zjh_gm_token";

  const PAGE_META = {
    dashboard: ["仪表盘", "江湖总览与实时状态"],
    online: ["在线玩家", "实时会话与即时干预"],
    accounts: ["账号管理", "封禁 / 禁言 / 重置密码"],
    roles: ["角色管理", "属性、背包、装备与任务"],
    ops: ["全服运营", "公告与在线福利发放"],
    world: ["世界与配置", "场景刷怪、运行时开关、配置热更"],
    system: ["备份与审计", "数据库快照、服务日志、操作留痕"],
  };

  const state = {
    token: localStorage.getItem(TOKEN_KEY) || "",
    user: null,
    page: "dashboard",
    onlineTimer: null,
    onlineData: [],
    accountsPage: 1,
    rolesPage: 1,
    roleDetail: null,
    roleTab: "base",
    roleBagType: 1,
    auditPage: 1,
    switches: null,
  };

  class ApiError extends Error {
    constructor(message, status) {
      super(message);
      this.status = status;
    }
  }

  // ---------- 基础工具 ----------

  function esc(value) {
    return String(value == null ? "" : value).replace(/[&<>"']/g, (ch) => ({
      "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
    }[ch]));
  }

  function num(value) {
    const n = Number(value);
    if (!Number.isFinite(n)) return "0";
    return n.toLocaleString("zh-CN");
  }

  function fmtTime(ts) {
    if (!ts) return "-";
    const d = new Date(Number(ts) * 1000);
    if (Number.isNaN(d.getTime())) return "-";
    return d.toLocaleString("zh-CN", { hour12: false });
  }

  function fmtDuration(seconds) {
    let s = Math.max(0, Math.floor(Number(seconds) || 0));
    const d = Math.floor(s / 86400);
    s %= 86400;
    const h = Math.floor(s / 3600);
    s %= 3600;
    const m = Math.floor(s / 60);
    s %= 60;
    if (d) return `${d} 天 ${h} 小时`;
    if (h) return `${h} 小时 ${m} 分`;
    if (m) return `${m} 分 ${s} 秒`;
    return `${s} 秒`;
  }

  function toast(message, kind) {
    const el = $("#toast");
    el.textContent = message;
    el.className = "toast " + (kind === "err" ? "err" : "ok");
    clearTimeout(toast._timer);
    toast._timer = setTimeout(() => el.classList.add("hidden"), 3600);
  }

  async function api(path, options) {
    const opts = options || {};
    const headers = {};
    if (opts.body !== undefined) headers["Content-Type"] = "application/json";
    if (state.token) headers["Authorization"] = "Bearer " + state.token;
    let res;
    try {
      res = await fetch(path, {
        method: opts.method || "GET",
        headers,
        body: opts.body !== undefined ? JSON.stringify(opts.body) : undefined,
      });
    } catch (err) {
      throw new ApiError("网络请求失败：" + err.message, 0);
    }
    let payload = null;
    try {
      payload = await res.json();
    } catch (err) {
      payload = null;
    }
    if (!res.ok || !payload || payload.ok === false) {
      if (res.status === 401 && state.token) {
        state.token = "";
        localStorage.removeItem(TOKEN_KEY);
        showLogin("登录已失效，请重新登录");
      }
      throw new ApiError((payload && payload.error) || ("HTTP " + res.status), res.status);
    }
    return payload.data;
  }

  // ---------- 弹窗 ----------

  let modalState = null; // { resolve, collect, danger }

  function openModal(options) {
    const modal = $("#modal");
    $("#modal-title").textContent = options.title || "确认操作";
    const body = $("#modal-body");
    body.innerHTML = options.bodyHtml || "";
    const ok = $("#modal-ok");
    ok.textContent = options.okText || "确认";
    ok.className = "btn " + (options.danger === false ? "primary" : "danger");
    modal.classList.remove("hidden");
    modal.setAttribute("aria-hidden", "false");
    return new Promise((resolve) => {
      modalState = { resolve, collect: options.collect || null };
    });
  }

  function closeModal(value) {
    const current = modalState;
    modalState = null;
    const modal = $("#modal");
    modal.classList.add("hidden");
    modal.setAttribute("aria-hidden", "true");
    $("#modal-body").innerHTML = "";
    if (current) current.resolve(value);
  }

  function confirmModal(title, bodyHtml, okText, danger) {
    return openModal({ title, bodyHtml, okText: okText || "确认", danger: danger !== false });
  }

  function fieldValue(root, name) {
    const el = root.querySelector('[name="' + name + '"]');
    return el ? el.value : "";
  }

  function formField(label, name, value, type, extra) {
    return '<label class="field"><span>' + esc(label) + "</span><input name=\"" + name
      + '" type="' + (type || "text") + '" value="' + esc(value == null ? "" : value)
      + '" ' + (extra || "") + "></label>";
  }

  // ---------- 登录 ----------

  function showLogin(message) {
    stopOnlineTimer();
    $("#app-view").classList.add("hidden");
    $("#login-view").classList.remove("hidden");
    $("#login-error").textContent = message || "";
    const user = $("#login-user");
    if (user) user.focus();
  }

  async function enterApp(me) {
    state.user = me;
    $("#login-view").classList.add("hidden");
    $("#app-view").classList.remove("hidden");
    $("#who").textContent = (me && me.username) || "GM";
    $("#server-name").textContent = (me && me.server_name) || "";
    const badge = $("#mode-badge");
    const online = !!(me && me.online_available);
    badge.textContent = online ? "在线联动" : "离线模式";
    badge.className = "badge" + (online ? "" : " offline");
    await switchPage("dashboard");
  }

  async function tryRestore() {
    if (!state.token) {
      showLogin("");
      return;
    }
    try {
      const me = await api("/api/auth/me");
      await enterApp(me);
    } catch (err) {
      if (err.status !== 401) showLogin(err.message);
    }
  }

  async function doLogin(ev) {
    ev.preventDefault();
    const btn = $("#login-btn");
    const error = $("#login-error");
    error.textContent = "";
    btn.disabled = true;
    btn.textContent = "登录中…";
    try {
      const data = await api("/api/auth/login", {
        method: "POST",
        body: { username: $("#login-user").value.trim(), password: $("#login-pass").value },
      });
      state.token = data.token;
      localStorage.setItem(TOKEN_KEY, data.token);
      $("#login-pass").value = "";
      const me = await api("/api/auth/me");
      await enterApp(me);
    } catch (err) {
      error.textContent = err.message;
    } finally {
      btn.disabled = false;
      btn.textContent = "登 录";
    }
  }

  async function doLogout() {
    try {
      await api("/api/auth/logout", { method: "POST" });
    } catch (err) {
      /* token 已失效也照常退出 */
    }
    state.token = "";
    localStorage.removeItem(TOKEN_KEY);
    showLogin("已退出登录");
  }

  // ---------- 导航 ----------

  function stopOnlineTimer() {
    if (state.onlineTimer) {
      clearInterval(state.onlineTimer);
      state.onlineTimer = null;
    }
  }

  function startOnlineTimer() {
    stopOnlineTimer();
    if (!$("#auto-refresh").checked) return;
    state.onlineTimer = setInterval(() => {
      if (state.page === "online" && !$("#app-view").classList.contains("hidden")) {
        loadOnline().catch(() => {});
      }
    }, 5000);
  }

  async function switchPage(page) {
    state.page = page;
    $$(".nav-item").forEach((btn) => btn.classList.toggle("active", btn.dataset.page === page));
    $$(".page").forEach((sec) => sec.classList.toggle("active", sec.id === "page-" + page));
    const meta = PAGE_META[page] || ["", ""];
    $("#page-title").textContent = meta[0];
    $("#page-sub").textContent = meta[1];
    if (page !== "online") stopOnlineTimer();
    try {
      await loadPage(page);
    } catch (err) {
      toast(err.message, "err");
    }
  }

  async function loadPage(page) {
    if (page === "dashboard") return loadDashboard();
    if (page === "online") return loadOnline();
    if (page === "accounts") return loadAccounts();
    if (page === "roles") return loadRoles();
    if (page === "ops") return loadOps();
    if (page === "world") return loadWorld();
    if (page === "system") return loadSystem();
  }

  // ---------- 仪表盘 ----------

  async function loadDashboard() {
    const d = await api("/api/dashboard");
    $("#kpi-online").textContent = num(d.online);
    $("#kpi-accounts").textContent = num(d.total_accounts);
    $("#kpi-roles").textContent = num(d.total_roles);
    $("#kpi-deleted").textContent = num(d.deleted_roles);
    $("#kpi-money").textContent = num(d.total_money);
    $("#kpi-gold").textContent = num(d.total_unbind_gold);
    $("#online-pill").textContent = "在线 " + num(d.online);
    $("#uptime").textContent = "已运行 " + fmtDuration(d.uptime_seconds);
    state.switches = d.switches;

    const scenes = d.scene_online || [];
    const max = Math.max(1, ...scenes.map((s) => s.online));
    $("#scene-online").innerHTML = scenes.length
      ? scenes.map((s) =>
          '<div class="scene-item"><div><b>' + esc(s.scene_name || ("地图 " + s.scene_id))
          + '</b> <span class="muted">#' + esc(s.scene_id) + "</span></div>"
          + '<div class="row"><span class="bar"><i style="width:' + Math.round((s.online / max) * 100)
          + '%"></i></span><span class="num">' + num(s.online) + " 人</span></div></div>"
        ).join("")
      : '<p class="empty">当前没有在线玩家</p>';

    $("#recent-audit").innerHTML = renderAuditTable(d.recent_audit || []);
    if (state.page === "world") renderSwitches(d.switches);
  }

  // ---------- 在线 ----------

  async function loadOnline() {
    const d = await api("/api/online");
    state.onlineData = d.sessions || [];
    $("#online-pill").textContent = "在线 " + num(state.onlineData.length);
    const rows = state.onlineData.map((s) => {
      const elapsed = Math.max(0, Math.floor(Date.now() / 1000) - Number(s.connected_at || 0));
      return "<tr>"
        + "<td>" + esc(s.role_id) + "</td>"
        + "<td><b>" + esc(s.role_name) + "</b></td>"
        + "<td>" + esc(s.uid) + "</td>"
        + "<td>" + esc(s.scene_name || ("#" + s.scene_id)) + "</td>"
        + "<td>" + esc(s.x) + ", " + esc(s.y) + "</td>"
        + "<td>" + esc(s.peer) + "</td>"
        + "<td>" + fmtDuration(elapsed) + "</td>"
        + '<td><div class="actions">'
        + '<button class="btn ghost" data-act="heal" data-id="' + s.role_id + '">满血</button>'
        + '<button class="btn ghost" data-act="tp" data-id="' + s.role_id + '">传送</button>'
        + '<button class="btn ghost" data-act="whisper" data-id="' + s.role_id + '">私信</button>'
        + '<button class="btn ghost" data-act="grant" data-id="' + s.role_id + '">发道具</button>'
        + '<button class="btn danger" data-act="kick" data-id="' + s.role_id + '">踢下线</button>'
        + "</div></td></tr>";
    }).join("");
    $("#online-table").innerHTML = state.onlineData.length
      ? '<table><thead><tr><th>角色ID</th><th>角色名</th><th>UID</th><th>场景</th><th>坐标</th>'
        + "<th>IP</th><th>在线</th><th>操作</th></tr></thead><tbody>" + rows + "</tbody></table>"
      : '<p class="empty">当前没有在线会话</p>';
    if (!$("#auto-refresh").checked) stopOnlineTimer();
    else if (!state.onlineTimer) startOnlineTimer();
  }

  async function onlineAction(act, roleId) {
    if (act === "heal") {
      const r = await api("/api/roles/" + roleId + "/heal", { method: "POST" });
      toast("已回满气血/内力（在线 " + r.online + "）");
      return;
    }
    if (act === "kick") {
      const values = await openModal({
        title: "踢下线 #" + roleId,
        bodyHtml: "<p>确认将角色 <b>#" + esc(roleId) + "</b> 强制踢下线？</p>"
          + formField("原因（会发给玩家）", "reason", "您已被管理员请离游戏"),
        okText: "踢下线",
        collect: (root) => ({ reason: fieldValue(root, "reason").trim() }),
      });
      if (!values) return;
      const r = await api("/api/online/" + roleId + "/kick", { method: "POST", body: values });
      toast("已踢下线 " + r.kicked + " 个连接");
      await loadOnline();
      return;
    }
    if (act === "tp") {
      const values = await openModal({
        title: "强制传送 #" + roleId,
        bodyHtml: formField("场景 ID", "scene_id", "1001", "number", "required min=1")
          + '<div class="row">' + formField("X", "x", "320", "number") + formField("Y", "y", "320", "number") + "</div>",
        okText: "传送",
        danger: false,
        collect: (root) => ({
          scene_id: Number(fieldValue(root, "scene_id")),
          x: Number(fieldValue(root, "x")),
          y: Number(fieldValue(root, "y")),
        }),
      });
      if (!values) return;
      const r = await api("/api/roles/" + roleId + "/teleport", { method: "POST", body: values });
      toast("已传送至 " + r.scene_id + "（" + r.x + ", " + r.y + "）");
      return;
    }
    if (act === "whisper") {
      const values = await openModal({
        title: "系统私信 #" + roleId,
        bodyHtml: '<label class="field"><span>内容</span><textarea name="text" rows="3" maxlength="300" required></textarea></label>',
        okText: "发送",
        danger: false,
        collect: (root) => ({ text: fieldValue(root, "text").trim() }),
      });
      if (!values) return;
      const r = await api("/api/online/" + roleId + "/whisper", { method: "POST", body: values });
      toast("已送达 " + r.delivered + " 个连接");
      return;
    }
    if (act === "grant") {
      const values = await openModal({
        title: "发放道具给 #" + roleId,
        bodyHtml: '<div class="row">' + formField("物品 ID", "goods_id", "100001", "number", "required")
          + formField("数量", "num", "1", "number", "min=1 max=999") + "</div>",
        okText: "发放",
        danger: false,
        collect: (root) => ({
          goods_id: Number(fieldValue(root, "goods_id")),
          num: Number(fieldValue(root, "num")),
        }),
      });
      if (!values) return;
      const r = await api("/api/roles/" + roleId + "/items/grant", { method: "POST", body: values });
      toast("已发放 " + (r.item && r.item.name ? r.item.name : values.goods_id) + " ×" + r.num);
    }
  }

  // ---------- 账号 ----------

  async function loadAccounts(page) {
    if (page) state.accountsPage = page;
    const q = $("#account-q").value.trim();
    const d = await api("/api/accounts?q=" + encodeURIComponent(q) + "&page=" + state.accountsPage + "&page_size=20");
    const rows = (d.items || []).map((a) => {
      const ban = a.ban_active
        ? '<span class="tag red">已封禁</span><span class="muted">' + (a.banned_until === -1 ? "永久" : "至 " + fmtTime(a.banned_until)) + "</span>"
        : '<span class="tag gray">正常</span>';
      const mute = a.mute_active
        ? '<span class="tag gold">禁言中</span>'
        : '<span class="tag gray">可发言</span>';
      return "<tr>"
        + "<td>" + esc(a.uid) + "</td>"
        + "<td><b>" + esc(a.username) + "</b></td>"
        + "<td>" + num(a.role_count) + "</td>"
        + "<td>" + ban + (a.ban_reason ? '<div class="hint">' + esc(a.ban_reason) + "</div>" : "") + "</td>"
        + "<td>" + mute + "</td>"
        + "<td>" + fmtTime(a.created_at) + "</td>"
        + '<td><div class="actions">'
        + (a.ban_active
            ? '<button class="btn ghost" data-act="unban" data-id="' + a.uid + '">解封</button>'
            : '<button class="btn danger" data-act="ban" data-id="' + a.uid + '">封禁</button>')
        + (a.mute_active
            ? '<button class="btn ghost" data-act="unmute" data-id="' + a.uid + '">解除禁言</button>'
            : '<button class="btn ghost" data-act="mute" data-id="' + a.uid + '">禁言</button>')
        + '<button class="btn ghost" data-act="password" data-id="' + a.uid + '">重置密码</button>'
        + "</div></td></tr>";
    }).join("");
    $("#account-table").innerHTML = d.items && d.items.length
      ? "<table><thead><tr><th>UID</th><th>账号</th><th>角色数</th><th>封禁状态</th><th>禁言状态</th><th>注册时间</th><th>操作</th></tr></thead><tbody>" + rows + "</tbody></table>"
      : '<p class="empty">没有匹配的账号</p>';
    renderPager("#account-pager", d, state.accountsPage, (p) => loadAccounts(p).catch((e) => toast(e.message, "err")));
  }

  async function accountAction(act, uid) {
    if (act === "unban") {
      const ok = await confirmModal("解除封禁", "<p>确认解除账号 <b>UID " + esc(uid) + "</b> 的封禁？</p>", "解封");
      if (!ok) return;
      await api("/api/accounts/" + uid + "/ban", { method: "POST", body: { duration_minutes: 0 } });
      toast("已解封");
      return loadAccounts();
    }
    if (act === "ban") {
      const values = await openModal({
        title: "封禁账号 UID " + uid,
        bodyHtml: '<label class="field"><span>时长</span><select name="duration_minutes">'
          + '<option value="10">10 分钟</option><option value="60" selected>1 小时</option>'
          + '<option value="1440">24 小时</option><option value="-1">永久封禁</option></select></label>'
          + formField("原因（会展示给玩家）", "reason", "违反游戏规则"),
        okText: "执行封禁",
        collect: (root) => ({
          duration_minutes: Number(fieldValue(root, "duration_minutes")),
          reason: fieldValue(root, "reason").trim(),
        }),
      });
      if (!values) return;
      const r = await api("/api/accounts/" + uid + "/ban", { method: "POST", body: values });
      toast("已封禁，踢下线 " + r.kicked + " 个连接");
      return loadAccounts();
    }
    if (act === "unmute") {
      const ok = await confirmModal("解除禁言", "<p>确认解除账号 <b>UID " + esc(uid) + "</b> 的禁言？</p>", "解除");
      if (!ok) return;
      await api("/api/accounts/" + uid + "/mute", { method: "POST", body: { duration_minutes: 0 } });
      toast("已解除禁言");
      return loadAccounts();
    }
    if (act === "mute") {
      const values = await openModal({
        title: "禁言账号 UID " + uid,
        bodyHtml: '<label class="field"><span>时长</span><select name="duration_minutes">'
          + '<option value="10">10 分钟</option><option value="30">30 分钟</option>'
          + '<option value="60">1 小时</option><option value="1440">24 小时</option>'
          + '<option value="-1">永久禁言</option></select></label>',
        okText: "执行禁言",
        collect: (root) => ({ duration_minutes: Number(fieldValue(root, "duration_minutes")) }),
      });
      if (!values) return;
      await api("/api/accounts/" + uid + "/mute", { method: "POST", body: values });
      toast("已禁言");
      return loadAccounts();
    }
    if (act === "password") {
      const values = await openModal({
        title: "重置账号密码 UID " + uid,
        bodyHtml: formField("新密码（1-64 位）", "password", "", "text", "required maxlength=64"),
        okText: "重置",
        collect: (root) => ({ password: fieldValue(root, "password") }),
      });
      if (!values) return;
      await api("/api/accounts/" + uid + "/password", { method: "POST", body: values });
      toast("密码已重置");
      return loadAccounts();
    }
  }

  // ---------- 分页 ----------

  function renderPager(selector, data, page, onGo) {
    const total = Number(data.total || 0);
    const size = Number(data.page_size || 20);
    const pages = Math.max(1, Math.ceil(total / size));
    const el = $(selector);
    el.innerHTML = "<span>共 " + num(total) + " 条 · 第 " + page + " / " + pages + " 页</span>"
      + '<button class="btn ghost" data-page="' + (page - 1) + '" ' + (page <= 1 ? "disabled" : "") + ">上一页</button>"
      + '<button class="btn ghost" data-page="' + (page + 1) + '" ' + (page >= pages ? "disabled" : "") + ">下一页</button>";
    $$("button[data-page]", el).forEach((btn) => {
      btn.addEventListener("click", () => {
        const target = Number(btn.dataset.page);
        if (target >= 1 && target <= pages && target !== page) onGo(target);
      });
    });
  }

  // ---------- 角色 ----------

  const JOB_NAMES = { 0: "刀客", 1: "剑客", 2: "枪客", 3: "弓手", 4: "医师", 5: "乐师" };
  const BAG_NAMES = { 0: "装备", 1: "药品", 2: "材料", 3: "任务", 4: "宝物" };

  async function loadRoles(page) {
    if (page) state.rolesPage = page;
    const q = $("#role-q").value.trim();
    const include = $("#role-deleted").checked ? "1" : "0";
    const d = await api("/api/roles?q=" + encodeURIComponent(q) + "&include_deleted=" + include
      + "&page=" + state.rolesPage + "&page_size=20");
    const rows = (d.items || []).map((r) => {
      const deleted = Number(r.deleted) === 1;
      return "<tr>"
        + "<td>" + esc(r.role_id) + "</td>"
        + "<td><b>" + esc(r.name) + "</b>" + (deleted ? ' <span class="tag red">已删除</span>' : "") + "</td>"
        + "<td>" + esc(r.username || "-") + "</td>"
        + "<td>" + esc(r.uid) + "</td>"
        + "<td>" + esc(JOB_NAMES[r.job] || r.job) + " / " + (Number(r.sex) ? "女" : "男") + "</td>"
        + "<td>" + esc(r.grade) + "</td>"
        + "<td>" + num(r.money) + "</td>"
        + "<td>" + num(r.unbind_gold) + "</td>"
        + "<td>" + esc(r.scene_id) + "</td>"
        + "<td>" + esc(r.hp) + " / " + esc(r.max_hp) + "</td>"
        + "<td>" + (r.online ? '<span class="tag">在线</span>' : '<span class="tag gray">离线</span>') + "</td>"
        + '<td><div class="actions">'
        + '<button class="btn ghost" data-act="detail" data-id="' + r.role_id + '">详情</button>'
        + (deleted
            ? '<button class="btn ghost" data-act="restore" data-id="' + r.role_id + '">恢复</button>'
            : '<button class="btn danger" data-act="delete" data-id="' + r.role_id + '">删除</button>')
        + "</div></td></tr>";
    }).join("");
    $("#role-table").innerHTML = d.items && d.items.length
      ? "<table><thead><tr><th>ID</th><th>角色名</th><th>账号</th><th>UID</th><th>职业/性别</th><th>等级</th>"
        + "<th>银两</th><th>元宝</th><th>场景</th><th>HP</th><th>状态</th><th>操作</th></tr></thead><tbody>"
        + rows + "</tbody></table>"
      : '<p class="empty">没有匹配的角色</p>';
    renderPager("#role-pager", d, state.rolesPage, (p) => loadRoles(p).catch((e) => toast(e.message, "err")));
  }

  async function roleAction(act, roleId) {
    if (act === "detail") return openDrawer(roleId);
    if (act === "restore") {
      const ok = await confirmModal("恢复角色", "<p>确认恢复角色 <b>#" + esc(roleId) + "</b>？</p>", "恢复");
      if (!ok) return;
      await api("/api/roles/" + roleId + "/restore", { method: "POST" });
      toast("角色已恢复");
      return loadRoles();
    }
    if (act === "delete") {
      const ok = await confirmModal("删除角色", "<p>确认删除角色 <b>#" + esc(roleId) + "</b>？</p><p class=\"hint\">软删除，可在「含已删除」里恢复。</p>", "删除");
      if (!ok) return;
      const r = await api("/api/roles/" + roleId, { method: "DELETE" });
      toast("角色已删除，踢下线 " + r.kicked + " 个连接");
      return loadRoles();
    }
  }

  async function openDrawer(roleId) {
    state.roleId = Number(roleId);
    state.roleTab = "base";
    state.roleBagType = 1;
    $$("#drawer-tabs .tab").forEach((t) => t.classList.toggle("active", t.dataset.tab === "base"));
    $("#drawer").classList.remove("hidden");
    $("#drawer").setAttribute("aria-hidden", "false");
    await refreshDrawer();
  }

  function closeDrawer() {
    $("#drawer").classList.add("hidden");
    $("#drawer").setAttribute("aria-hidden", "true");
    state.roleDetail = null;
  }

  async function refreshDrawer() {
    const d = await api("/api/roles/" + state.roleId);
    state.roleDetail = d;
    $("#drawer-title").textContent = d.role.name;
    $("#drawer-sub").textContent = "role_id " + d.role.role_id + " · 账号 " + (d.role.username || "-")
      + " · " + (d.online ? "在线" : "离线");
    renderDrawerBody();
  }

  function renderDrawerBody() {
    const d = state.roleDetail;
    if (!d) return;
    const body = $("#drawer-body");
    if (state.roleTab === "base") body.innerHTML = renderBaseTab(d);
    else if (state.roleTab === "bag") body.innerHTML = renderBagTab(d);
    else if (state.roleTab === "equip") body.innerHTML = renderEquipTab(d);
    else body.innerHTML = renderQuestTab(d);
  }

  function renderBaseTab(d) {
    const r = d.role;
    const v = d.vip || { vip_level: 0, vip_title: "VIP0·江湖散人", total_gold: 0, claimed_tiers: [], next_tier: null };
    const nextHint = v.next_tier
      ? ("距 " + v.next_tier.title + " 还差 " + num(v.next_tier.remaining_gold) + " 元宝")
      : "已达最高 VIP8 满级";
    const vipOpts = [0, 1, 2, 3, 4, 5, 6, 7, 8].map((lv) =>
      '<option value="' + lv + '"' + (Number(v.vip_level) === lv ? " selected" : "") + '>VIP' + lv + "</option>"
    ).join("");
    return '<div class="kv-grid">'
      + kv("等级", r.grade) + kv("经验", num(r.exp)) + kv("银两", num(r.money))
      + kv("元宝", num(r.unbind_gold)) + kv("VIP 等级", v.vip_title) + kv("累计充值", num(v.total_gold) + " 元宝")
      + kv("气血", r.hp + " / " + r.max_hp) + kv("内力", r.mp + " / " + r.max_mp)
      + kv("职业", JOB_NAMES[r.job] || r.job) + kv("性别", Number(r.sex) ? "女" : "男")
      + kv("场景", r.scene_id) + kv("坐标", r.map_x + ", " + r.map_y)
      + kv("状态", Number(r.deleted) ? "已删除" : "正常") + kv("在线", d.online ? "是" : "否")
      + "</div>"
      + '<p class="section-title">VIP 与元宝充值管理（' + esc(nextHint) + "）</p>"
      + '<div class="stack">'
      + '<div class="row">'
      + formField("充值发放元宝（同步累计VIP进度）", "vip_add_gold", "648", "number", "min=1 max=500000")
      + '<button class="btn gold" data-role-act="vip-charge">补单发元宝</button>'
      + '<label class="field"><span>直设 VIP 档位</span><select name="vip_set_level">' + vipOpts + "</select></label>"
      + '<button class="btn primary" data-role-act="vip-set">设置 VIP 并补发奖励</button>'
      + "</div>"
      + '<p class="hint">已领档位：' + (v.claimed_tiers && v.claimed_tiers.length ? v.claimed_tiers.map((x) => "VIP" + x).join("、") : "无")
      + " · 阶梯门槛：60 / 300 / 980 / 3,280 / 6,480 / 12,800 / 28,800 / 64,800 元宝</p>"
      + "</div>"
      + '<p class="section-title">属性编辑</p>'
      + '<div class="stack">'
      + '<div class="row">' + formField("等级", "grade", r.grade, "number", "min=1 max=999")
      + formField("经验", "exp", r.exp, "number", "min=0") + formField("银两", "money", r.money, "number", "min=0")
      + formField("元宝", "unbind_gold", r.unbind_gold, "number", "min=0") + "</div>"
      + '<div class="row">' + formField("HP", "hp", r.hp, "number", "min=0") + formField("MaxHP", "max_hp", r.max_hp, "number", "min=1")
      + formField("MP", "mp", r.mp, "number", "min=0") + formField("MaxMP", "max_mp", r.max_mp, "number", "min=1") + "</div>"
      + '<div class="row">' + formField("场景 ID", "scene_id", r.scene_id, "number", "min=1")
      + formField("X", "map_x", r.map_x, "number", "min=0") + formField("Y", "map_y", r.map_y, "number", "min=0")
      + formField("角色名", "name", r.name) + "</div>"
      + '<div class="row"><button class="btn primary" data-role-act="save-base">保存属性</button>'
      + '<button class="btn gold" data-role-act="heal">一键回满</button>'
      + '<button class="btn ghost" data-role-act="tp">强制传送</button>'
      + (Number(r.deleted)
          ? '<button class="btn ghost" data-role-act="restore">恢复角色</button>'
          : '<button class="btn danger" data-role-act="delete">删除角色</button>')
      + "</div></div>";
  }

  function kv(label, value) {
    return '<div class="kv"><span>' + esc(label) + "</span><b>" + esc(value) + "</b></div>";
  }

  function renderBagTab(d) {
    const type = state.roleBagType;
    const entries = (d.bags && d.bags[String(type)]) || [];
    const slots = entries.length
      ? entries.map((entry) => {
          const item = entry.item || {};
          return '<div class="slot"><div><b>' + esc(item.name || ("物品 " + item.id)) + "</b>"
            + '<div class="hint">格 ' + entry.slot + " · ID " + esc(item.id) + "</div></div>"
            + '<div class="row"><em>×' + esc(item.num || 1) + "</em>"
            + '<button class="btn ghost small" data-role-act="del-item" data-bag="' + type
            + '" data-slot="' + entry.slot + '">删</button></div></div>';
        }).join("")
      : '<p class="empty">该页签没有物品</p>';
    return '<div class="bag-tabs">'
      + Object.keys(BAG_NAMES).map((key) =>
          '<button class="btn ghost small' + (Number(key) === type ? " active" : "") + '" data-bag-tab="' + key + '">'
          + BAG_NAMES[key] + "</button>").join("")
      + '<button class="btn danger small" data-role-act="clear-bag">清空该页签</button>'
      + "</div>"
      + '<div class="slot-grid">' + slots + "</div>"
      + '<p class="section-title">发放道具</p>'
      + '<div class="item-form">' + formField("物品 ID", "goods_id", "100001", "number", "min=1")
      + formField("数量", "num", "1", "number", "min=1 max=999")
      + '<button class="btn primary" data-role-act="grant">发放</button></div>'
      + '<p class="hint">物品必须存在于 config/items.json。</p>';
  }

  function renderEquipTab(d) {
    const entries = Object.entries(d.equips || {});
    if (!entries.length) return '<p class="empty">当前没有装备</p>';
    const SLOTS = { 0: "头盔", 1: "项链", 2: "衣服", 3: "护腕", 4: "武器", 5: "戒指", 6: "鞋子", 7: "饰品" };
    return '<div class="kv-grid">' + entries.map(([slot, item]) =>
      kv(SLOTS[slot] || ("槽位 " + slot), (item.name || item.id) + (item.num > 1 ? " ×" + item.num : ""))
    ).join("") + "</div>";
  }

  function renderQuestTab(d) {
    const quests = d.quests || [];
    const STATE = { 0: "未接取", 1: "进行中", 2: "可交付", 3: "已完成" };
    const rows = quests.map((q) =>
      "<tr><td>" + esc(q.quest_id) + "</td><td>" + esc(STATE[q.state] || q.state) + "</td>"
      + "<td>" + esc(q.progress) + "</td>"
      + '<td><div class="actions">'
      + '<button class="btn ghost small" data-role-act="edit-quest" data-quest="' + q.quest_id + '">改状态</button>'
      + '<button class="btn danger small" data-role-act="del-quest" data-quest="' + q.quest_id + '">删除</button>'
      + "</div></td></tr>").join("");
    return (quests.length
      ? "<table><thead><tr><th>任务 ID</th><th>状态</th><th>进度</th><th>操作</th></tr></thead><tbody>" + rows + "</tbody></table>"
      : '<p class="empty">该角色没有任务记录</p>')
      + '<p class="section-title">新增 / 覆盖任务</p>'
      + '<div class="item-form">' + formField("任务 ID", "quest_id", "100001", "number", "min=1")
      + '<label class="field"><span>状态</span><select name="state">'
      + Object.keys(STATE).map((k) => '<option value="' + k + '">' + STATE[k] + "</option>").join("")
      + "</select></label>"
      + formField("进度", "progress", "0", "number", "min=0")
      + '<button class="btn primary" data-role-act="set-quest">写入</button></div>';
  }

  async function drawerAction(act, target) {
    const roleId = state.roleId;
    if (act === "save-base") {
      const root = $("#drawer-body");
      const fields = {};
      ["grade", "exp", "money", "unbind_gold", "hp", "max_hp", "mp", "max_mp",
        "scene_id", "map_x", "map_y", "name"].forEach((key) => {
        const el = root.querySelector('[name="' + key + '"]');
        if (!el) return;
        fields[key] = key === "name" ? el.value.trim() : Number(el.value);
      });
      const r = await api("/api/roles/" + roleId, { method: "PUT", body: { fields } });
      toast("属性已保存" + (r.online ? "，已实时推送" : ""));
      await refreshDrawer();
      await loadRoles();
      return;
    }
    if (act === "vip-charge") {
      const root = $("#drawer-body");
      const amount = Number(root.querySelector('[name="vip_add_gold"]').value || 0);
      if (amount <= 0) return toast("请输入大于 0 的元宝数量", "err");
      const r = await api("/api/roles/" + roleId + "/vip", {
        method: "POST",
        body: { add_gold: amount, grant_rewards: true },
      });
      const extra = r.newly_unlocked_tiers && r.newly_unlocked_tiers.length
        ? ("，新解锁 VIP" + r.newly_unlocked_tiers.join("/VIP") + " 并已发奖")
        : "";
      toast("已发放 " + num(amount) + " 元宝（当前 " + r.vip_title + "）" + extra);
      await refreshDrawer();
      await loadRoles();
      return;
    }
    if (act === "vip-set") {
      const root = $("#drawer-body");
      const lvl = Number(root.querySelector('[name="vip_set_level"]').value || 0);
      const r = await api("/api/roles/" + roleId + "/vip", {
        method: "POST",
        body: { set_vip_level: lvl, grant_rewards: true },
      });
      const extra = r.newly_unlocked_tiers && r.newly_unlocked_tiers.length
        ? ("，已补发 VIP" + r.newly_unlocked_tiers.join("/VIP") + " 奖励")
        : "";
      toast("已设为 " + r.vip_title + extra);
      await refreshDrawer();
      await loadRoles();
      return;
    }
    if (act === "heal") {
      const r = await api("/api/roles/" + roleId + "/heal", { method: "POST" });
      toast("已回满 " + r.hp + " HP / " + r.mp + " MP");
      await refreshDrawer();
      return;
    }
    if (act === "tp") {
      const values = await openModal({
        title: "强制传送 " + (state.roleDetail ? state.roleDetail.role.name : roleId),
        bodyHtml: formField("场景 ID", "scene_id", state.roleDetail ? state.roleDetail.role.scene_id : "1001", "number", "required")
          + '<div class="row">' + formField("X", "x", "320", "number") + formField("Y", "y", "320", "number") + "</div>",
        okText: "传送",
        danger: false,
        collect: (root) => ({
          scene_id: Number(fieldValue(root, "scene_id")),
          x: Number(fieldValue(root, "x")),
          y: Number(fieldValue(root, "y")),
        }),
      });
      if (!values) return;
      await api("/api/roles/" + roleId + "/teleport", { method: "POST", body: values });
      toast("传送完成");
      await refreshDrawer();
      await loadRoles();
      return;
    }
    if (act === "delete") {
      const ok = await confirmModal("删除角色", "<p>确认删除当前角色？软删除，可恢复。</p>", "删除");
      if (!ok) return;
      await api("/api/roles/" + roleId, { method: "DELETE" });
      toast("角色已删除");
      closeDrawer();
      await loadRoles();
      return;
    }
    if (act === "restore") {
      await api("/api/roles/" + roleId + "/restore", { method: "POST" });
      toast("角色已恢复");
      await refreshDrawer();
      await loadRoles();
      return;
    }
    if (act === "del-item") {
      const bag = Number(target.dataset.bag);
      const slot = Number(target.dataset.slot);
      const ok = await confirmModal("删除物品", "<p>确认删除页签 " + BAG_NAMES[bag] + " 格位 " + slot + " 的物品？</p>", "删除");
      if (!ok) return;
      await api("/api/roles/" + roleId + "/items/" + bag + "/" + slot, { method: "DELETE" });
      toast("物品已删除");
      await refreshDrawer();
      return;
    }
    if (act === "clear-bag") {
      const bag = state.roleBagType;
      const ok = await confirmModal("清空页签", "<p>确认清空 <b>" + BAG_NAMES[bag] + "</b> 页签中的全部物品？</p>", "清空");
      if (!ok) return;
      const r = await api("/api/roles/" + roleId + "/items/clear", { method: "POST", body: { bag_type: bag } });
      toast("已移除 " + r.removed + " 件物品");
      await refreshDrawer();
      return;
    }
    if (act === "grant") {
      const root = $("#drawer-body");
      const values = {
        goods_id: Number(fieldValue(root, "goods_id")),
        num: Number(fieldValue(root, "num")),
      };
      if (!values.goods_id) return toast("请填写物品 ID", "err");
      const r = await api("/api/roles/" + roleId + "/items/grant", { method: "POST", body: values });
      toast("已发放 " + (r.item && r.item.name ? r.item.name : values.goods_id) + " ×" + r.num);
      await refreshDrawer();
      return;
    }
    if (act === "set-quest") {
      const root = $("#drawer-body");
      const values = {
        state: Number(fieldValue(root, "state")),
        progress: [Number(fieldValue(root, "progress") || 0)],
      };
      const questId = Number(fieldValue(root, "quest_id"));
      if (!questId) return toast("请填写任务 ID", "err");
      await api("/api/roles/" + roleId + "/quests/" + questId, { method: "PUT", body: values });
      toast("任务状态已写入");
      await refreshDrawer();
      return;
    }
    if (act === "edit-quest") {
      const questId = Number(target.dataset.quest);
      const current = (state.roleDetail.quests || []).find((q) => Number(q.quest_id) === questId) || {};
      const values = await openModal({
        title: "修改任务 #" + questId,
        bodyHtml: '<label class="field"><span>状态</span><select name="state">'
          + ["0|未接取", "1|进行中", "2|可交付", "3|已完成"].map((pair) => {
              const [val, label] = pair.split("|");
              return '<option value="' + val + '"' + (Number(current.state) === Number(val) ? " selected" : "") + ">" + label + "</option>";
            }).join("") + "</select></label>"
          + formField("进度", "progress", current.progress || 0, "number", "min=0"),
        okText: "保存",
        danger: false,
        collect: (root) => ({ state: Number(fieldValue(root, "state")), progress: [Number(fieldValue(root, "progress"))] }),
      });
      if (!values) return;
      await api("/api/roles/" + roleId + "/quests/" + questId, { method: "PUT", body: values });
      toast("任务已更新");
      await refreshDrawer();
      return;
    }
    if (act === "del-quest") {
      const questId = Number(target.dataset.quest);
      const ok = await confirmModal("删除任务", "<p>确认删除任务记录 <b>#" + questId + "</b>？</p>", "删除");
      if (!ok) return;
      await api("/api/roles/" + roleId + "/quests/" + questId, { method: "DELETE" });
      toast("任务已删除");
      await refreshDrawer();
    }
  }

  // ---------- 全服运营 ----------

  async function loadOps() {
    /* 表单常驻，无需预取 */
  }

  async function sendNotice(ev) {
    ev.preventDefault();
    const text = $("#notice-text").value.trim();
    const sender = $("#notice-sender").value.trim() || "系统公告";
    const channel = Number($("#notice-channel").value);
    if (!text) return;
    const ok = await confirmModal("全服公告",
      '<p>确认向所有在线玩家广播？</p><p class="hint">' + esc(text.slice(0, 120)) + "</p>", "广播");
    if (!ok) return;
    const r = await api("/api/broadcast/notice", { method: "POST", body: { text, sender, channel } });
    toast(r.online_available ? "已推送 " + r.delivered + " 人" : "离线模式：公告未推送到游戏服");
    $("#notice-text").value = "";
    if (state.page === "dashboard") await loadDashboard();
  }

  async function grantOnline(ev) {
    ev.preventDefault();
    const goodsId = Number($("#grant-goods").value);
    const numCount = Number($("#grant-num").value);
    const notice = $("#grant-notice").value.trim();
    if (!goodsId) return;
    const ok = await confirmModal("全服发福利",
      "<p>确认给当前所有在线角色发放 <b>物品 " + esc(goodsId) + " × " + esc(numCount) + "</b>？</p>"
      + '<p class="hint">此操作会直接写库并实时推送，包裹已满者跳过。</p>', "确认发放");
    if (!ok) return;
    const r = await api("/api/broadcast/grant-online", {
      method: "POST", body: { goods_id: goodsId, num: numCount, notice },
    });
    toast(r.online_available ? "已发放给 " + r.delivered + " 名在线玩家" : "离线模式：没有在线玩家可发放");
  }

  async function quickNotice(ev) {
    ev.preventDefault();
    const text = $("#quick-notice-text").value.trim();
    const sender = $("#quick-notice-sender").value.trim() || "系统公告";
    if (!text) return;
    const r = await api("/api/broadcast/notice", { method: "POST", body: { text, sender, channel: 7 } });
    $("#quick-notice-text").value = "";
    toast(r.online_available ? "已广播给 " + r.delivered + " 人" : "离线模式：公告未推送");
    await loadDashboard();
  }

  // ---------- 世界与配置 ----------

  function renderSwitches(switches) {
    if (!switches) return;
    state.switches = switches;
    $("#switches").innerHTML =
      '<label class="switch"><input type="checkbox" data-switch="monster_ai"'
      + (switches.monster_ai ? " checked" : "") + "><span>怪物 AI（索敌 / 巡逻 / 反击）</span></label>"
      + '<label class="switch"><input type="checkbox" data-switch="scene_extras"'
      + (switches.scene_extras ? " checked" : "") + "><span>场景扩展（引导 / 快捷传送）</span></label>";
  }

  async function loadWorld() {
    const [scenes, configs] = await Promise.all([api("/api/world/scenes"), api("/api/configs")]);
    const rows = (scenes || []).map((s) =>
      "<tr><td>" + esc(s.scene_id) + "</td><td><b>" + esc(s.name) + "</b></td>"
      + "<td>" + num(s.online) + "</td><td>" + num(s.monsters_alive) + " / " + num(s.monsters_total) + "</td>"
      + '<td><button class="btn gold small" data-act="respawn" data-id="' + s.scene_id + '">刷新怪物</button></td></tr>'
    ).join("");
    $("#scene-table").innerHTML = scenes && scenes.length
      ? "<table><thead><tr><th>场景ID</th><th>名称</th><th>在线</th><th>存活 / 总数</th><th>操作</th></tr></thead><tbody>"
        + rows + "</tbody></table>"
      : '<p class="empty">没有场景数据</p>';
    const select = $("#config-name");
    const current = select.value;
    select.innerHTML = (configs || []).map((c) =>
      '<option value="' + esc(c.name) + '">' + esc(c.name) + "（" + Math.round((c.size || 0) / 1024) + " KB）</option>"
    ).join("");
    if (current) select.value = current;
    const dash = await api("/api/dashboard");
    renderSwitches(dash.switches);
  }

  async function worldAction(act, el) {
    if (act === "respawn") {
      const sceneId = Number(el.dataset.id);
      const ok = await confirmModal("刷新怪物", "<p>确认复活场景 <b>#" + sceneId + "</b> 的全部死亡怪物？</p>", "刷新");
      if (!ok) return;
      const r = await api("/api/world/scenes/" + sceneId + "/respawn", { method: "POST" });
      toast(r.online_available ? "已复活 " + r.revived + " 只怪物" : "离线模式：仅记录操作");
      return loadWorld();
    }
  }

  async function toggleSwitch(el) {
    const name = el.dataset.switch;
    const value = el.checked;
    try {
      const r = await api("/api/world/toggle", { method: "POST", body: { name, value } });
      renderSwitches(r);
      toast(name + " 已" + (value ? "开启" : "关闭"));
    } catch (err) {
      el.checked = !value;
      toast(err.message, "err");
    }
  }

  async function loadConfig() {
    const name = $("#config-name").value;
    if (!name) return;
    const d = await api("/api/configs/" + encodeURIComponent(name));
    $("#config-editor").value = d.text || "";
    $("#config-status").textContent = "已载入 " + name
      + (d.json === null ? "（当前不是合法 JSON）" : "");
  }

  function formatConfig() {
    const editor = $("#config-editor");
    try {
      const parsed = JSON.parse(editor.value);
      editor.value = JSON.stringify(parsed, null, 2);
      $("#config-status").textContent = "格式化完成";
    } catch (err) {
      toast("JSON 语法错误：" + err.message, "err");
      $("#config-status").textContent = "语法错误：" + err.message;
    }
  }

  async function saveConfig() {
    const name = $("#config-name").value;
    const text = $("#config-editor").value;
    if (!name) return;
    let parsed;
    try {
      parsed = JSON.parse(text);
    } catch (err) {
      toast("JSON 语法错误：" + err.message, "err");
      return;
    }
    const ok = await confirmModal("保存配置 " + name,
      "<p>保存后会先跑资源白名单校验，通过则自动备份并热重载。</p>"
      + '<p class="hint">顶层类型：' + (Array.isArray(parsed) ? "数组" : typeof parsed) + "</p>", "校验并保存");
    if (!ok) return;
    const r = await api("/api/configs/" + encodeURIComponent(name), { method: "PUT", body: { text } });
    $("#config-status").textContent = "已保存 " + name + (r.backup ? "，备份 " + r.backup : "");
    toast("配置已保存并热重载");
  }

  // ---------- 备份与审计 ----------

  async function loadSystem() {
    await Promise.all([loadBackups(), loadAudit(1), loadLogs()]);
  }

  async function loadBackups() {
    const items = await api("/api/backups");
    $("#backup-list").innerHTML = items && items.length
      ? "<table><thead><tr><th>文件</th><th>大小</th><th>时间</th></tr></thead><tbody>"
        + items.map((b) => "<tr><td>" + esc(b.name) + "</td><td>" + Math.round(b.size / 1024) + " KB</td><td>"
          + fmtTime(b.mtime) + "</td></tr>").join("") + "</tbody></table>"
      : '<p class="empty">还没有快照</p>';
  }

  async function snapshot() {
    const ok = await confirmModal("数据库快照", "<p>确认立即复制当前 SQLite 存档到备份目录？</p>", "立即快照", false);
    if (!ok) return;
    const r = await api("/api/backups/snapshot", { method: "POST" });
    toast("快照已生成：" + r.name);
    await loadBackups();
  }

  async function loadLogs() {
    const keyword = $("#log-keyword").value.trim();
    const d = await api("/api/logs/server?lines=300&keyword=" + encodeURIComponent(keyword));
    $("#log-tail").textContent = (d.lines && d.lines.length) ? d.lines.join("\n") : "（无日志内容）";
    $("#log-tail").scrollTop = $("#log-tail").scrollHeight;
  }

  async function loadAudit(page) {
    state.auditPage = page || 1;
    const action = $("#audit-action").value.trim();
    const target = $("#audit-target").value.trim();
    const d = await api("/api/logs/audit?action=" + encodeURIComponent(action)
      + "&target_id=" + encodeURIComponent(target)
      + "&page=" + state.auditPage + "&page_size=30");
    $("#audit-table").innerHTML = renderAuditTable(d.items || []);
    renderPager("#audit-pager", d, state.auditPage, (p) => loadAudit(p).catch((e) => toast(e.message, "err")));
  }

  function renderAuditTable(items) {
    if (!items || !items.length) return '<p class="empty">暂无记录</p>';
    return "<table><thead><tr><th>时间</th><th>操作者</th><th>动作</th><th>对象</th><th>IP</th><th>结果</th><th>详情</th></tr></thead><tbody>"
      + items.map((a) =>
        "<tr><td>" + fmtTime(a.created_at) + "</td><td>" + esc(a.operator) + "</td><td><b>" + esc(a.action) + "</b></td>"
        + "<td>" + esc(a.target_type) + (a.target_id ? " #" + esc(a.target_id) : "") + "</td>"
        + "<td>" + esc(a.remote_ip || "-") + "</td>"
        + "<td>" + (Number(a.ok) ? '<span class="tag">成功</span>' : '<span class="tag red">失败</span>') + "</td>"
        + '<td class="wrap"><span class="hint">' + esc(JSON.stringify(a.detail || {}).slice(0, 160)) + "</span></td></tr>"
      ).join("") + "</tbody></table>";
  }

  // ---------- 事件绑定 ----------

  function bindEvents() {
    $("#login-form").addEventListener("submit", doLogin);
    $("#logout-btn").addEventListener("click", doLogout);

    $("#nav").addEventListener("click", (ev) => {
      const btn = ev.target.closest(".nav-item");
      if (btn) switchPage(btn.dataset.page);
    });

    $("#modal-ok").addEventListener("click", () => {
      if (!modalState) return;
      if (modalState.collect) {
        let value;
        try {
          value = modalState.collect($("#modal-body"));
        } catch (err) {
          toast(err.message, "err");
          return;
        }
        if (value === null || value === undefined) return;
        closeModal(value);
      } else {
        closeModal(true);
      }
    });
    $$("[data-close-modal]").forEach((el) => el.addEventListener("click", () => closeModal(null)));
    document.addEventListener("keydown", (ev) => {
      if (ev.key === "Escape" && modalState) closeModal(null);
    });

    $$("[data-close-drawer]").forEach((el) => el.addEventListener("click", closeDrawer));

    $("#quick-notice-form").addEventListener("submit", (ev) => quickNotice(ev).catch((e) => toast(e.message, "err")));
    $("#notice-form").addEventListener("submit", (ev) => sendNotice(ev).catch((e) => toast(e.message, "err")));
    $("#grant-online-form").addEventListener("submit", (ev) => grantOnline(ev).catch((e) => toast(e.message, "err")));
    $("#account-search").addEventListener("submit", (ev) => {
      ev.preventDefault();
      loadAccounts(1).catch((e) => toast(e.message, "err"));
    });
    $("#role-search").addEventListener("submit", (ev) => {
      ev.preventDefault();
      loadRoles(1).catch((e) => toast(e.message, "err"));
    });
    $("#log-form").addEventListener("submit", (ev) => {
      ev.preventDefault();
      loadLogs().catch((e) => toast(e.message, "err"));
    });
    $("#audit-form").addEventListener("submit", (ev) => {
      ev.preventDefault();
      loadAudit(1).catch((e) => toast(e.message, "err"));
    });

    $("#online-refresh").addEventListener("click", () => loadOnline().catch((e) => toast(e.message, "err")));
    $("#auto-refresh").addEventListener("change", () => {
      if ($("#auto-refresh").checked) startOnlineTimer();
      else stopOnlineTimer();
    });

    $("#switch-refresh").addEventListener("click", () => loadWorld().catch((e) => toast(e.message, "err")));
    $("#config-load").addEventListener("click", () => loadConfig().catch((e) => toast(e.message, "err")));
    $("#config-format").addEventListener("click", formatConfig);
    $("#config-save").addEventListener("click", () => saveConfig().catch((e) => toast(e.message, "err")));
    $("#snapshot-btn").addEventListener("click", () => snapshot().catch((e) => toast(e.message, "err")));

    // 表格 / 卡片里的动态按钮统一委托
    document.addEventListener("click", (ev) => {
      const onlineBtn = ev.target.closest("#online-table [data-act]");
      if (onlineBtn) {
        onlineAction(onlineBtn.dataset.act, Number(onlineBtn.dataset.id)).catch((e) => toast(e.message, "err"));
        return;
      }
      const accountBtn = ev.target.closest("#account-table [data-act]");
      if (accountBtn) {
        accountAction(accountBtn.dataset.act, Number(accountBtn.dataset.id)).catch((e) => toast(e.message, "err"));
        return;
      }
      const roleBtn = ev.target.closest("#role-table [data-act]");
      if (roleBtn) {
        roleAction(roleBtn.dataset.act, Number(roleBtn.dataset.id)).catch((e) => toast(e.message, "err"));
        return;
      }
      const worldBtn = ev.target.closest("#scene-table [data-act]");
      if (worldBtn) {
        worldAction(worldBtn.dataset.act, worldBtn).catch((e) => toast(e.message, "err"));
        return;
      }
      const roleAct = ev.target.closest("[data-role-act]");
      if (roleAct) {
        drawerAction(roleAct.dataset.roleAct, roleAct).catch((e) => toast(e.message, "err"));
        return;
      }
      const bagTab = ev.target.closest("[data-bag-tab]");
      if (bagTab) {
        state.roleBagType = Number(bagTab.dataset.bagTab);
        renderDrawerBody();
        return;
      }
    });

    $("#switches").addEventListener("change", (ev) => {
      const input = ev.target.closest("[data-switch]");
      if (input) toggleSwitch(input);
    });

    $("#drawer-tabs").addEventListener("click", (ev) => {
      const tab = ev.target.closest(".tab");
      if (!tab) return;
      state.roleTab = tab.dataset.tab;
      $$("#drawer-tabs .tab").forEach((t) => t.classList.toggle("active", t === tab));
      renderDrawerBody();
    });

    $("#modal").addEventListener("click", (ev) => {
      if (ev.target.id === "modal" || ev.target.hasAttribute("data-close-modal")) closeModal(null);
    });
    $("#drawer").addEventListener("click", (ev) => {
      if (ev.target.id === "drawer" || ev.target.hasAttribute("data-close-drawer")) closeDrawer();
    });
  }

  // ---------- 启动 ----------

  document.addEventListener("DOMContentLoaded", () => {
    bindEvents();
    tryRestore();
  });
})();
