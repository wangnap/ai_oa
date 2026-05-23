<template>
  <div v-if="!token" class="login-page">
    <div class="login-visual">
      <div class="login-brand-mark">AI</div>
      <h1>AI Office Copilot</h1>
      <p>组织、审批、任务、知识库、权限管理和智能体协同的一体化办公控制台。</p>
      <div class="login-demo">
        <span>演示账号</span>
        <strong>系统管理员：admin / 123456</strong>
        <strong>人事经理：manager / 123456</strong>
        <strong>普通员工：employee / 123456</strong>
      </div>
    </div>
    <div class="login-card">
      <h2>登录系统</h2>
      <el-form label-position="top" @submit.prevent>
        <el-form-item label="账号">
          <el-input v-model="loginForm.username" placeholder="admin" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" show-password placeholder="123456" />
        </el-form-item>
        <el-button type="primary" size="large" class="login-button" :loading="loginLoading" @click="login">
          登录
        </el-button>
      </el-form>
    </div>
  </div>

  <el-container v-else class="app-shell">
    <el-aside width="236px" class="sidebar">
      <div class="brand">
        <div class="brand-mark">AI</div>
        <div>
          <div class="brand-name">Office Copilot</div>
          <div class="brand-subtitle">智能办公协同系统</div>
        </div>
      </div>

      <el-menu :default-active="activeView" class="nav-menu" @select="activeView = $event">
        <div class="nav-section-label">AI 协同</div>
        <el-menu-item index="chat"><el-icon><ChatDotRound /></el-icon><span>AI 工作台</span></el-menu-item>
        <div class="nav-section-label">基础办公</div>
        <el-menu-item index="attendance"><el-icon><Clock /></el-icon><span>考勤管理</span></el-menu-item>
        <el-menu-item index="meeting"><el-icon><Calendar /></el-icon><span>日程会议</span></el-menu-item>
        <el-menu-item index="notice"><el-icon><Bell /></el-icon><span>公告通知</span></el-menu-item>
        <div class="nav-section-label">流程审批</div>
        <el-menu-item index="leave"><el-icon><Calendar /></el-icon><span>请假流程</span></el-menu-item>
        <el-menu-item index="reimbursement"><el-icon><Money /></el-icon><span>报销流程</span></el-menu-item>
        <el-menu-item index="flow"><el-icon><Connection /></el-icon><span>流程设计</span></el-menu-item>
        <div class="nav-section-label">系统管理</div>
        <el-menu-item index="org"><el-icon><OfficeBuilding /></el-icon><span>组织架构</span></el-menu-item>
        <el-menu-item index="rbac"><el-icon><Lock /></el-icon><span>权限管理</span></el-menu-item>
        <el-menu-item index="system"><el-icon><Monitor /></el-icon><span>系统状态</span></el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div>
          <div class="page-title">{{ currentTitle }}</div>
          <div class="page-meta">后端接口：{{ apiBase }}</div>
        </div>
        <div class="top-actions">
          <div v-if="currentUser" class="user-badge">
            <strong>{{ currentUser.displayName }}</strong>
            <span>{{ roleNames(currentUser.roles) }}</span>
          </div>
          <el-tag :type="healthOk ? 'success' : 'danger'" effect="light">
            {{ healthOk ? '服务在线' : '服务离线' }}
          </el-tag>
          <el-button :icon="Refresh" @click="refreshAll">刷新</el-button>
          <el-button @click="logout">退出</el-button>
        </div>
      </el-header>

      <el-main class="workspace">
        <section v-if="activeView === 'chat'" class="overview-strip">
          <div class="overview-card primary">
            <span>当前登录</span>
            <strong>{{ currentUser?.displayName || '-' }}</strong>
            <em>{{ roleNames(currentUser?.roles) }}</em>
          </div>
          <div class="overview-card">
            <span>审批待办</span>
            <strong>{{ approvalTodos.length }}</strong>
            <em>Flowable 待处理任务</em>
          </div>
          <div class="overview-card">
            <span>请假流程</span>
            <strong>{{ leaves.length }}</strong>
            <em>已发起流程实例</em>
          </div>
          <div class="overview-card">
            <span>今日会议</span>
            <strong>{{ todayTodos.meetingCount }}</strong>
            <em>日程会议提醒</em>
          </div>
        </section>

        <section v-if="activeView === 'chat'" class="view-layout chat-layout">
          <div class="panel chat-panel">
            <div class="panel-header">
              <div>
                <h2>AI 办公协同工作台</h2>
                <p>自然语言入口 + 多智能体协同 + RAG 规则增强 + Function Calling 业务执行。</p>
              </div>
              <el-button :icon="Delete" :disabled="chatHistory.length === 0" @click="clearChatHistory">清空会话</el-button>
            </div>
            <div class="quick-row">
              <el-button v-for="item in quickPrompts" :key="item" @click="chatInput = item">{{ item }}</el-button>
            </div>
            <div ref="chatHistoryRef" class="chat-history">
              <div v-for="(item, index) in chatHistory" :key="index" class="chat-item">
                <div class="chat-question">{{ item.question }}</div>
                <div class="chat-answer">
                  <div class="agent-line">
                    <el-tag size="small">{{ item.response.agent }}</el-tag>
                    <span>{{ item.response.intent }}</span>
                  </div>
                  <p>{{ item.response.answer }}</p>
                  <div v-if="item.response.trace?.length" class="react-trace">
                    <div class="trace-title">ReAct 执行轨迹</div>
                    <div v-for="(step, stepIndex) in item.response.trace" :key="stepIndex" class="trace-step" :class="traceTypeClass(step.type)">
                      <div class="trace-marker">{{ stepIndex + 1 }}</div>
                      <div class="trace-content">
                        <div class="trace-head">
                          <el-tag size="small" effect="plain">{{ traceTypeText(step.type) }}</el-tag>
                          <span>{{ step.agent }}</span>
                        </div>
                        <p>{{ step.content }}</p>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <el-empty v-if="chatHistory.length === 0" description="还没有对话记录" />
            </div>
            <div class="composer">
              <el-input v-model="chatInput" type="textarea" :rows="3" resize="none" placeholder="例如：帮我请3天假 / 发起餐饮报销 / 安排需求评审会 / 汇总今日待办" @keydown.ctrl.enter="sendChat" />
              <el-button type="primary" :icon="Promotion" :loading="chatLoading" @click="sendChat">发送</el-button>
            </div>
          </div>
          <div class="panel side-panel">
            <h3>协同 Agent</h3>
            <div class="agent-list">
              <div v-for="agent in agents" :key="agent.name" class="agent-card">
                <el-icon><component :is="agent.icon" /></el-icon>
                <div><strong>{{ agent.name }}</strong><span>{{ agent.desc }}</span></div>
              </div>
            </div>
          </div>
        </section>

        <section v-if="activeView === 'attendance'" class="view-layout single">
          <div class="page-heading-panel">
            <div>
              <h2>考勤管理</h2>
              <p>维护员工上下班打卡记录，AI 待办会自动汇总异常考勤。</p>
            </div>
            <div class="toolbar-actions">
              <el-button type="primary" :icon="Clock" @click="checkIn">上班打卡</el-button>
              <el-button :icon="Clock" @click="checkOut">下班打卡</el-button>
              <el-button :icon="Refresh" @click="loadAttendanceRecords">刷新</el-button>
            </div>
          </div>
          <div class="panel data-panel">
            <el-table :data="attendanceRecords" height="560">
              <el-table-column prop="workDate" label="日期" width="120" />
              <el-table-column prop="checkInTime" label="上班时间" width="180" />
              <el-table-column prop="checkOutTime" label="下班时间" width="180" />
              <el-table-column prop="status" label="状态" width="110" />
              <el-table-column prop="remark" label="备注" />
            </el-table>
          </div>
        </section>

        <section v-if="activeView === 'meeting'" class="view-layout single">
          <div class="page-heading-panel">
            <div>
              <h2>日程会议</h2>
              <p>集中管理会议安排，AI 可根据自然语言创建会议并生成会议纪要。</p>
            </div>
            <div class="toolbar-actions">
              <el-button type="primary" :icon="CirclePlus" @click="meetingDialog.visible = true">新建会议</el-button>
              <el-button :icon="Refresh" @click="loadMeetings">刷新</el-button>
            </div>
          </div>
          <div class="panel data-panel">
            <el-table :data="meetings" height="560">
              <el-table-column prop="title" label="主题" />
              <el-table-column prop="startTime" label="开始时间" width="180" />
              <el-table-column prop="endTime" label="结束时间" width="180" />
              <el-table-column prop="location" label="地点" width="140" />
              <el-table-column prop="participants" label="参会人" />
            </el-table>
          </div>
        </section>

        <section v-if="activeView === 'notice'" class="view-layout single">
          <div class="page-heading-panel">
            <div>
              <h2>公告通知</h2>
              <p>发布企业公告和通知，AI 可生成公告正文或提炼公告重点。</p>
            </div>
            <div class="toolbar-actions">
              <el-button type="primary" :icon="CirclePlus" @click="noticeDialog.visible = true">发布公告</el-button>
              <el-button :icon="Refresh" @click="loadNotices">刷新</el-button>
            </div>
          </div>
          <div class="panel data-panel">
            <el-table :data="notices" height="560">
              <el-table-column prop="title" label="标题" />
              <el-table-column prop="scope" label="范围" width="120" />
              <el-table-column prop="createdAt" label="发布时间" width="180" />
              <el-table-column prop="content" label="内容摘要" />
            </el-table>
          </div>
        </section>

        <section v-if="activeView === 'org'" class="view-layout org-layout">
          <div class="panel">
            <div class="panel-header compact">
              <h2>部门管理</h2>
              <el-button type="primary" :icon="CirclePlus" @click="openCreateDepartment">新增部门</el-button>
            </div>
            <div class="tenant-box compact-tenant">
              <span>当前企业</span>
              <strong>{{ organization.tenantName || '未加载' }}</strong>
            </div>
            <el-table :data="organization.departments" height="520">
              <el-table-column prop="id" label="ID" width="72" />
              <el-table-column prop="name" label="部门名称" />
              <el-table-column label="上级部门" width="160">
                <template #default="{ row }">{{ departmentName(row.parentId) }}</template>
              </el-table-column>
              <el-table-column prop="manager" label="负责人" width="140" />
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="{ row }">
                  <el-button size="small" @click="openEditDepartment(row)">编辑</el-button>
                  <el-button size="small" type="danger" @click="deleteDepartment(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div class="panel">
            <div class="panel-header compact">
              <h2>用户与角色</h2>
              <el-button :icon="Refresh" @click="loadOrganization">刷新</el-button>
            </div>
            <el-table :data="organization.users" height="420">
              <el-table-column prop="id" label="ID" width="72" />
              <el-table-column prop="displayName" label="姓名" width="120" />
              <el-table-column prop="username" label="账号" width="120" />
              <el-table-column prop="departmentName" label="部门" />
              <el-table-column label="角色" width="220">
                <template #default="{ row }">{{ roleNames(row.roles) }}</template>
              </el-table-column>
            </el-table>
          </div>
        </section>

        <section v-if="activeView === 'rbac'" class="view-layout single">
          <div class="panel rbac-panel">
            <el-tabs v-model="rbacTab">
              <el-tab-pane label="用户管理" name="users">
                <div class="tab-toolbar">
                  <div><strong>用户管理</strong><span>维护账号、部门、状态和角色</span></div>
                  <el-button type="primary" :icon="CirclePlus" @click="openCreateUser">新增用户</el-button>
                </div>
                <el-table :data="adminUsers" height="560">
                  <el-table-column prop="username" label="账号" width="140" />
                  <el-table-column prop="displayName" label="姓名" width="130" />
                  <el-table-column prop="departmentName" label="部门" width="180" />
                  <el-table-column label="角色">
                    <template #default="{ row }">{{ roleNames(row.roles) }}</template>
                  </el-table-column>
                  <el-table-column label="状态" width="100">
                    <template #default="{ row }">
                      <el-tag :type="row.enabled === 1 ? 'success' : 'info'">{{ row.enabled === 1 ? '启用' : '禁用' }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="250" fixed="right">
                    <template #default="{ row }">
                      <el-button size="small" @click="openEditUser(row)">编辑</el-button>
                      <el-button size="small" @click="openPassword(row)">改密</el-button>
                      <el-button size="small" type="danger" @click="deleteUser(row)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-tab-pane>

              <el-tab-pane label="角色管理" name="roles">
                <div class="tab-toolbar">
                  <div><strong>角色管理</strong><span>维护角色基础信息和权限分配</span></div>
                  <el-button type="primary" :icon="CirclePlus" @click="openCreateRole">新增角色</el-button>
                </div>
                <el-table :data="roles" height="560" @row-click="selectRole">
                  <el-table-column prop="code" label="编码" width="170" />
                  <el-table-column prop="name" label="角色名" width="170" />
                  <el-table-column prop="description" label="说明" />
                  <el-table-column label="权限数" width="100">
                    <template #default="{ row }">{{ row.permissions?.length || 0 }}</template>
                  </el-table-column>
                  <el-table-column label="操作" width="160">
                    <template #default="{ row }">
                      <el-button size="small" @click.stop="openEditRole(row)">编辑</el-button>
                      <el-button size="small" type="danger" @click.stop="deleteRole(row)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-tab-pane>

              <el-tab-pane label="权限清单" name="permissions">
                <div class="tab-toolbar">
                  <div><strong>权限清单</strong><span>系统内置权限点，按模块分组展示</span></div>
                </div>
                <el-table :data="permissions" height="560">
                  <el-table-column prop="module" label="模块" width="140" />
                  <el-table-column prop="code" label="权限编码" width="220" />
                  <el-table-column prop="name" label="权限名称" width="180" />
                  <el-table-column prop="description" label="说明" />
                </el-table>
              </el-tab-pane>
            </el-tabs>
          </div>
        </section>

        <section v-if="activeView === 'leave'" class="view-layout single">
          <div class="page-heading-panel">
            <div>
              <h2>请假流程</h2>
              <p>员工发起请假申请，Flowable 按审批流转；AI 可补全请假原因并检索请假规则。</p>
            </div>
            <div class="toolbar-actions">
              <el-button type="primary" :icon="CirclePlus" @click="leaveDialog.visible = true">发起请假</el-button>
              <el-button @click="activeView = 'flow'">流程设计</el-button>
              <el-button :icon="Refresh" @click="loadLeaves">刷新</el-button>
            </div>
          </div>
          <div class="panel data-panel">
            <el-tabs v-model="leaveTab">
              <el-tab-pane label="请假申请" name="list">
                <el-table :data="leaves" height="560">
                  <el-table-column prop="id" label="ID" width="72" />
                  <el-table-column prop="days" label="天数" width="80" />
                  <el-table-column prop="reason" label="原因" />
                  <el-table-column label="状态" width="140">
                    <template #default="{ row }">
                      <el-tag :type="leaveStatusType(row.status)">{{ leaveStatusText(row.status) }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="createdAt" label="提交时间" width="180" />
                  <el-table-column label="操作" width="160" fixed="right">
                    <template #default="{ row }">
                      <el-button size="small" type="primary" plain @click="openApprovalFlow(row)">流程</el-button>
                      <el-button size="small" @click="openApprovalRecords(row)">记录</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-tab-pane>
              <el-tab-pane label="审批待办" name="todo">
                <div class="todo-list spacious">
                  <div v-for="task in approvalTodos" :key="task.taskId" class="todo-item">
                    <div class="todo-head">
                      <div>
                        <strong>{{ approvalTaskText(task.taskName) }}</strong>
                        <span>流程：{{ task.processInstanceId }}</span>
                      </div>
                      <el-tag>{{ approvalBusinessStatus(task) }}</el-tag>
                    </div>
                    <div class="todo-body">
                      <div><span>类型</span><strong>{{ approvalBusinessTypeText(task.businessType) }}</strong></div>
                      <div><span>申请单</span><strong>#{{ approvalBusinessId(task) }}</strong></div>
                      <div class="todo-reason"><span>摘要</span><strong>{{ approvalBusinessSummary(task) }}</strong></div>
                    </div>
                    <el-input v-model="approvalComments[task.taskId]" class="todo-comment" placeholder="审批意见" />
                    <div class="todo-actions">
                      <el-button type="success" @click="approveTask(task, true)">通过</el-button>
                      <el-button type="danger" plain @click="approveTask(task, false)">驳回</el-button>
                      <el-button v-if="task.leave" @click="openApprovalFlow(task.leave)">流程</el-button>
                      <el-button @click="openApprovalRecordsByTask(task)">记录</el-button>
                    </div>
                  </div>
                  <el-empty v-if="approvalTodos.length === 0" description="当前账号没有审批待办" />
                </div>
              </el-tab-pane>
            </el-tabs>
          </div>
        </section>

        <section v-if="activeView === 'reimbursement'" class="view-layout single">
          <div class="page-heading-panel">
            <div>
              <h2>报销流程</h2>
              <p>员工提交费用报销，系统进入审批流程；AI 可识别金额、类型和事由并补全表单。</p>
            </div>
            <div class="toolbar-actions">
              <el-button type="primary" :icon="CirclePlus" @click="reimbursementDialog.visible = true">发起报销</el-button>
              <el-button :icon="Refresh" @click="loadReimbursements">刷新</el-button>
            </div>
          </div>
          <div class="panel data-panel">
            <el-table :data="reimbursements" height="560">
              <el-table-column prop="id" label="ID" width="72" />
              <el-table-column prop="amount" label="金额" width="110" />
              <el-table-column prop="expenseType" label="费用类型" width="130" />
              <el-table-column prop="reason" label="事由" />
              <el-table-column prop="status" label="状态" width="130" />
              <el-table-column prop="createdAt" label="提交时间" width="180" />
            </el-table>
          </div>
        </section>

        <section v-if="activeView === 'flow'" class="flow-page">
          <div class="page-heading-panel">
            <div>
              <h2>流程设计</h2>
              <p>编辑请假审批节点并部署为新的 Flowable 流程版本，新发起的申请会使用最新版本。</p>
            </div>
            <div class="flow-version-meta">
              <span>当前版本</span>
              <strong>v{{ leaveFlowDefinition.versionNo ?? 0 }}</strong>
            </div>
          </div>

          <div class="designer-layout flow-page-designer">
            <div class="designer-canvas">
              <div class="designer-toolbar">
                <div>
                  <strong>{{ flowDesignerForm.name }}</strong>
                  <span>从左到右依次审批，任意节点驳回后流程结束。</span>
                </div>
                <div class="toolbar-actions">
                  <el-button :icon="Refresh" @click="resetFlowDesigner">重置</el-button>
                  <el-button type="primary" :icon="CirclePlus" @click="addFlowNode">新增节点</el-button>
                </div>
              </div>
              <div class="editable-flow">
                <div class="designer-node start-node">
                  <div class="node-dot">S</div>
                  <strong>提交申请</strong>
                </div>
                <div v-for="(node, index) in flowDesignerForm.nodes" :key="node.localId" class="designer-node approval-node" :class="{ active: selectedFlowNodeIndex === index }" @click="selectedFlowNodeIndex = index">
                  <div class="node-dot">{{ index + 1 }}</div>
                  <div>
                    <strong>{{ node.name || `审批节点${index + 1}` }}</strong>
                    <span>审批角色：{{ roleNameByCode(node.assigneeValue) }}</span>
                  </div>
                </div>
                <div class="designer-node end-node">
                  <div class="node-dot">E</div>
                  <strong>流程结束</strong>
                </div>
              </div>
            </div>

            <div class="designer-form">
              <h3>节点配置</h3>
              <el-form v-if="selectedFlowNode" label-position="top">
                <el-form-item label="流程名称">
                  <el-input v-model="flowDesignerForm.name" />
                </el-form-item>
                <el-form-item label="节点名称">
                  <el-input v-model="selectedFlowNode.name" />
                </el-form-item>
                <el-form-item label="审批角色">
                  <el-select v-model="selectedFlowNode.assigneeValue" filterable class="full-width">
                    <el-option v-for="role in roles" :key="role.id" :label="`${role.name}（${role.code}）`" :value="role.code" />
                  </el-select>
                </el-form-item>
                <div class="designer-actions">
                  <el-button @click="moveFlowNode(-1)" :disabled="selectedFlowNodeIndex <= 0">上移</el-button>
                  <el-button @click="moveFlowNode(1)" :disabled="selectedFlowNodeIndex >= flowDesignerForm.nodes.length - 1">下移</el-button>
                  <el-button type="danger" plain @click="removeFlowNode" :disabled="flowDesignerForm.nodes.length <= 1">删除</el-button>
                </div>
              </el-form>
              <el-empty v-else description="选择一个审批节点" />
              <div class="designer-save-bar">
                <el-button type="primary" :loading="flowDesignerSaving" @click="saveFlowDesigner">保存并部署</el-button>
              </div>
            </div>
          </div>
        </section>

        <section v-if="activeView === 'system'" class="view-layout single">
          <div class="panel">
            <h2>系统状态</h2>
            <div class="status-grid">
              <div class="status-card"><span>后端服务</span><strong>{{ healthOk ? 'UP' : 'DOWN' }}</strong></div>
              <div class="status-card"><span>Milvus</span><strong>{{ milvusStatus }}</strong></div>
              <div class="status-card"><span>RAG 模式</span><strong>LangChain4j + Milvus</strong></div>
            </div>
          </div>
        </section>
      </el-main>
    </el-container>

    <el-dialog v-model="approvalFlowDialog.visible" :title="`请假单 #${approvalFlowDialog.leave?.id || ''} 流程图`" width="860px">
      <div class="flow-dialog-body">
        <div class="flow-meta">
          <div><span>当前状态</span><strong>{{ leaveStatusText(approvalFlowDialog.leave?.status) }}</strong></div>
          <div><span>请假天数</span><strong>{{ approvalFlowDialog.leave?.days || '-' }} 天</strong></div>
          <div><span>提交时间</span><strong>{{ approvalFlowDialog.leave?.createdAt || '-' }}</strong></div>
        </div>
        <div class="process-canvas">
          <div class="process-flow detail-flow">
            <div v-for="(step, index) in leaveFlowSteps(approvalFlowDialog.leave?.status)" :key="step.key" :class="['flow-node', step.state]">
              <div class="node-dot">{{ index + 1 }}</div>
              <div>
                <strong>{{ step.title }}</strong>
                <span>{{ step.desc }}</span>
              </div>
            </div>
          </div>
        </div>
        <el-divider />
        <el-table :data="approvalRecords" max-height="260">
          <el-table-column prop="taskName" label="已处理节点" width="180">
            <template #default="{ row }">{{ approvalTaskText(row.taskName) }}</template>
          </el-table-column>
          <el-table-column label="结果" width="110">
            <template #default="{ row }">
              <el-tag :type="row.action === 'APPROVED' ? 'success' : 'danger'">{{ row.action === 'APPROVED' ? '通过' : '驳回' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="comment" label="审批意见" />
          <el-table-column prop="createdAt" label="处理时间" width="180" />
        </el-table>
      </div>
      <template #footer>
        <el-button @click="approvalFlowDialog.visible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="approvalRecordDialog.visible" :title="`请假单 #${approvalRecordDialog.leaveId || ''} 审批记录`" width="720px">
      <el-table :data="approvalRecords" max-height="420">
        <el-table-column prop="taskName" label="节点" width="180">
          <template #default="{ row }">{{ approvalTaskText(row.taskName) }}</template>
        </el-table-column>
        <el-table-column label="动作" width="110">
          <template #default="{ row }">
            <el-tag :type="row.action === 'APPROVED' ? 'success' : 'danger'">{{ row.action === 'APPROVED' ? '通过' : '驳回' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approverUserId" label="审批人ID" width="100" />
        <el-table-column prop="comment" label="意见" />
        <el-table-column prop="createdAt" label="时间" width="180" />
      </el-table>
      <template #footer>
        <el-button @click="approvalRecordDialog.visible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="leaveDialog.visible" title="发起请假" width="520px">
      <el-form label-position="top">
        <el-form-item label="请假天数"><el-input-number v-model="leaveForm.days" :min="1" :max="30" /></el-form-item>
        <el-form-item label="请假原因"><el-input v-model="leaveForm.reason" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="leaveDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="createLeave">提交申请</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reimbursementDialog.visible" title="发起报销" width="560px">
      <el-form label-position="top">
        <el-form-item label="报销金额"><el-input-number v-model="reimbursementForm.amount" :min="0.01" :precision="2" /></el-form-item>
        <el-form-item label="费用类型"><el-input v-model="reimbursementForm.expenseType" /></el-form-item>
        <el-form-item label="报销事由"><el-input v-model="reimbursementForm.reason" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reimbursementDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="createReimbursement">提交报销</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="meetingDialog.visible" title="新建会议" width="620px">
      <el-form label-position="top">
        <el-form-item label="会议主题"><el-input v-model="meetingForm.title" /></el-form-item>
        <el-form-item label="时间">
          <el-date-picker v-model="meetingForm.timeRange" type="datetimerange" start-placeholder="开始时间" end-placeholder="结束时间" value-format="YYYY-MM-DDTHH:mm:ss" class="full-width" />
        </el-form-item>
        <el-form-item label="地点"><el-input v-model="meetingForm.location" /></el-form-item>
        <el-form-item label="参会人"><el-input v-model="meetingForm.participants" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="meetingForm.description" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="meetingDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="createMeeting">创建会议</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="noticeDialog.visible" title="发布公告" width="620px">
      <el-form label-position="top">
        <el-form-item label="公告标题"><el-input v-model="noticeForm.title" /></el-form-item>
        <el-form-item label="发布范围"><el-input v-model="noticeForm.scope" /></el-form-item>
        <el-form-item label="公告内容"><el-input v-model="noticeForm.content" type="textarea" :rows="8" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="noticeDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="createNotice">发布公告</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="departmentDialog.visible" :title="departmentDialog.mode === 'create' ? '新增部门' : '编辑部门'" width="520px">
      <el-form label-position="top">
        <el-form-item label="部门名称"><el-input v-model="departmentForm.name" /></el-form-item>
        <el-form-item label="上级部门">
          <el-select v-model="departmentForm.parentId" clearable class="full-width">
            <el-option v-for="d in organization.departments.filter(item => item.id !== departmentDialog.id)" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-select v-model="departmentForm.managerUserId" clearable filterable class="full-width">
            <el-option v-for="u in organization.users" :key="u.id" :label="`${u.displayName}（${u.username}）`" :value="u.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="departmentDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="saveDepartment">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="userDialog.visible" :title="userDialog.mode === 'create' ? '新增用户' : '编辑用户'" width="520px">
      <el-form label-position="top">
        <el-form-item label="账号" v-if="userDialog.mode === 'create'"><el-input v-model="userForm.username" /></el-form-item>
        <el-form-item label="初始密码" v-if="userDialog.mode === 'create'"><el-input v-model="userForm.password" type="password" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="userForm.displayName" /></el-form-item>
        <el-form-item label="部门">
          <el-select v-model="userForm.departmentId" class="full-width">
            <el-option v-for="d in organization.departments" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="userForm.roleIds" multiple class="full-width">
            <el-option v-for="role in roles" :key="role.id" :label="role.name" :value="role.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态"><el-switch v-model="userForm.enabled" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="saveUser">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="passwordDialog.visible" title="修改密码" width="420px">
      <el-form label-position="top">
        <el-form-item label="新密码"><el-input v-model="passwordForm.password" type="password" show-password /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="savePassword">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="roleDialog.visible" :title="roleDialog.mode === 'create' ? '新增角色' : '编辑角色'" width="620px">
      <el-form label-position="top">
        <el-form-item label="编码" v-if="roleDialog.mode === 'create'"><el-input v-model="roleForm.code" /></el-form-item>
        <el-form-item label="名称"><el-input v-model="roleForm.name" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="roleForm.description" /></el-form-item>
        <el-form-item label="权限">
          <el-select v-model="roleForm.permissionIds" multiple filterable class="full-width">
            <el-option v-for="p in permissions" :key="p.id" :label="`${p.module} - ${p.name}`" :value="p.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="saveRole">保存</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Bell, Calendar, ChatDotRound, CirclePlus, Clock, Collection, Connection, Delete, Document, Lock, Money, Monitor, OfficeBuilding, Promotion, Refresh, Tools } from '@element-plus/icons-vue'

const apiBase = '/api'
const token = ref(localStorage.getItem('ai_oa_token') || '')
const activeView = ref('chat')
const healthOk = ref(false)
const milvusStatus = ref('未检测')
const currentUser = ref(null)
const loginLoading = ref(false)

const chatInput = ref('帮我请3天假')
const chatLoading = ref(false)
const chatHistory = ref([])
const chatHistoryRef = ref(null)
const leaves = ref([])
const reimbursements = ref([])
const attendanceRecords = ref([])
const meetings = ref([])
const notices = ref([])
const todayTodos = ref({ approvalCount: 0, meetingCount: 0, noticeCount: 0, attendanceExceptionCount: 0, items: [] })
const leaveFlowDefinition = ref({ name: '请假审批流', nodes: [] })
const approvalTodos = ref([])
const approvalRecords = ref([])
const approvalComments = ref({})

const organization = ref({ tenantName: '', departments: [], users: [] })
const adminUsers = ref([])
const roles = ref([])
const permissions = ref([])
const rbacTab = ref('users')

const loginForm = ref({ username: 'admin', password: '123456' })
const leaveForm = ref({ days: 1, reason: '个人事务' })
const reimbursementForm = ref({ amount: 320, expenseType: '餐饮', reason: '客户招待费用' })
const meetingForm = ref({ title: '需求评审会', description: '评审AI办公协同需求范围', timeRange: [], location: '会议室A', participants: '技术研发部, 产品部' })
const noticeForm = ref({ title: '办公系统试运行通知', content: 'AI智能办公协同系统进入试运行阶段，请各部门通过系统处理请假、报销、会议和公告事项。', scope: '全员' })

const leaveDialog = ref({ visible: false })
const reimbursementDialog = ref({ visible: false })
const meetingDialog = ref({ visible: false })
const noticeDialog = ref({ visible: false })
const departmentDialog = ref({ visible: false, mode: 'create', id: null })
const departmentForm = ref({ name: '', parentId: null, managerUserId: null })
const userDialog = ref({ visible: false, mode: 'create', id: null })
const userForm = ref({ username: '', password: '123456', displayName: '', departmentId: null, roleIds: [], enabled: 1 })
const passwordDialog = ref({ visible: false, id: null })
const passwordForm = ref({ password: '123456' })
const roleDialog = ref({ visible: false, mode: 'create', id: null })
const roleForm = ref({ code: '', name: '', description: '', permissionIds: [] })
const flowDesignerSaving = ref(false)
const flowDesignerForm = ref({ name: '请假审批流', nodes: [] })
const selectedFlowNodeIndex = ref(0)
const approvalFlowDialog = ref({ visible: false, leave: null })
const approvalRecordDialog = ref({ visible: false, leaveId: null })

const quickPrompts = ['帮我请3天假，原因是个人事务', '昨天招待客户花了320元，帮我发起餐饮报销', '明天下午3点和技术部开需求评审会', '汇总我今天的待办']
const agents = [
  { name: 'Orchestrator Agent', desc: '识别意图并分发协同任务', icon: Connection },
  { name: 'Tool Agent', desc: '调用请假、报销、会议、公告接口', icon: Tools },
  { name: 'RAG Agent', desc: '检索制度、流程规则和历史资料', icon: Collection },
  { name: 'Document Agent', desc: '生成公告、纪要、审批摘要', icon: Document }
]

const currentTitle = computed(() => ({
  chat: 'AI 工作台',
  org: '组织架构',
  rbac: '权限管理',
  attendance: '考勤管理',
  meeting: '日程会议',
  notice: '公告通知',
  leave: '请假审批',
  reimbursement: '报销审批',
  flow: '流程设计',
  system: '系统状态'
}[activeView.value]))

async function request(path, options = {}) {
  const response = await fetch(`${apiBase}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(token.value ? { Authorization: `Bearer ${token.value}` } : {}), ...(options.headers || {}) },
    ...options
  })
  const payload = await response.json()
  if (!response.ok || payload.code !== 0) throw new Error(payload.message || '请求失败')
  return payload.data
}

function roleNames(items) {
  return (items || []).map(item => item.name || item.code).join('，') || '-'
}

function departmentName(id) {
  if (!id) return '-'
  return organization.value.departments.find(item => item.id === id)?.name || '-'
}

function formatJson(value) {
  return value ? JSON.stringify(value, null, 2) : ''
}

function traceTypeText(type) {
  return {
    INTENT: 'Intent',
    ACTION: 'Action',
    OBSERVATION: 'Observation',
    FINAL: 'Final'
  }[type] || type || 'Step'
}

function traceTypeClass(type) {
  return {
    INTENT: 'intent',
    ACTION: 'action',
    OBSERVATION: 'observation',
    FINAL: 'final'
  }[type] || 'step'
}

async function scrollChatToBottom() {
  await nextTick()
  if (chatHistoryRef.value) {
    chatHistoryRef.value.scrollTop = chatHistoryRef.value.scrollHeight
  }
}

function clearChatHistory() {
  chatHistory.value = []
}

function leaveStatusText(status) {
  return {
    PENDING_MANAGER: '待部门负责人审批',
    PENDING_HR: '待 HR 审批',
    APPROVED: '已通过',
    REJECTED: '已驳回',
    CANCELED: '已取消'
  }[status] || status || '-'
}

function leaveStatusType(status) {
  return {
    PENDING_MANAGER: 'warning',
    PENDING_HR: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
    CANCELED: 'info'
  }[status] || 'info'
}

function approvalTaskText(taskName) {
  const configuredNode = (leaveFlowDefinition.value.nodes || []).find(node => node.nodeId === taskName)
  if (configuredNode) return configuredNode.name
  return {
    'Department Manager Approval': '部门负责人审批',
    'HR Approval': 'HR 审批'
  }[taskName] || taskName || '-'
}

function approvalBusinessTypeText(type) {
  return type === 'REIMBURSEMENT' ? '报销' : '请假'
}

function approvalBusinessStatus(task) {
  if (task.reimbursement) return task.reimbursement.status
  return leaveStatusText(task.leave?.status)
}

function approvalBusinessId(task) {
  return task.reimbursement?.id || task.leave?.id || '-'
}

function approvalBusinessSummary(task) {
  if (task.reimbursement) {
    return `${task.reimbursement.expenseType} / ${task.reimbursement.amount} 元 / ${task.reimbursement.reason}`
  }
  if (task.leave) {
    return `${task.leave.days} 天 / ${task.leave.reason}`
  }
  return '-'
}

function leaveFlowSteps(status) {
  const approvalNodes = (leaveFlowDefinition.value.nodes?.length ? leaveFlowDefinition.value.nodes : [
    { nodeId: 'managerApproval', name: '部门负责人审批', assigneeType: 'ROLE', assigneeValue: 'DEPARTMENT_MANAGER' },
    { nodeId: 'hrApproval', name: 'HR 审批', assigneeType: 'ROLE', assigneeValue: 'DEPARTMENT_MANAGER' }
  ]).map(node => ({
    key: node.nodeId,
    title: node.name,
    desc: `审批角色：${roleNameByCode(node.assigneeValue)}`
  }))
  const steps = [
    { key: 'submit', title: '提交申请', desc: '员工发起请假单' },
    ...approvalNodes,
    { key: 'finish', title: status === 'REJECTED' ? '流程驳回' : '流程完成', desc: status === 'REJECTED' ? '申请未通过' : '审批通过后结束' }
  ]
  if (status === 'APPROVED') return steps.map(step => ({ ...step, state: 'done' }))
  if (status === 'REJECTED') return steps.map((step, index) => ({ ...step, state: index === steps.length - 1 ? 'rejected' : 'done' }))
  if (status === 'CANCELED') return steps.map((step, index) => ({ ...step, state: index === 0 ? 'done' : index === steps.length - 1 ? 'rejected' : 'pending' }))
  return steps.map((step, index) => ({ ...step, state: index === 0 ? 'done' : index === 1 ? 'current' : 'pending' }))
}

const selectedFlowNode = computed(() => flowDesignerForm.value.nodes[selectedFlowNodeIndex.value])

function roleNameByCode(code) {
  const role = roles.value.find(item => item.code === code)
  return role ? role.name : (code || '-')
}

function normalizeRoleValue(node) {
  if (node.assigneeType === 'DEPARTMENT_MANAGER') return 'DEPARTMENT_MANAGER'
  if (node.assigneeType === 'HR_MANAGER') return 'DEPARTMENT_MANAGER'
  if (node.assigneeType === 'FIXED_USER') return roles.value[0]?.code || 'DEPARTMENT_MANAGER'
  return node.assigneeValue || roles.value[0]?.code || 'DEPARTMENT_MANAGER'
}

async function login() {
  loginLoading.value = true
  try {
    const data = await request('/auth/login', { method: 'POST', body: JSON.stringify(loginForm.value) })
    token.value = data.token
    currentUser.value = data.user
    localStorage.setItem('ai_oa_token', data.token)
    ElMessage.success('登录成功')
    await refreshAll()
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loginLoading.value = false
  }
}

function logout() {
  token.value = ''
  currentUser.value = null
  localStorage.removeItem('ai_oa_token')
}

async function checkHealth() {
  try { await request('/health'); healthOk.value = true } catch { healthOk.value = false }
}
async function loadCurrentUser() {
  if (!token.value) return
  try { currentUser.value = await request('/auth/me') } catch { logout() }
}
async function loadMilvusStatus() {
  try { milvusStatus.value = (await request('/rag/milvus/status')).status } catch { milvusStatus.value = '无法连接' }
}
async function loadOrganization() {
  try { organization.value = await request('/org') } catch { organization.value = { tenantName: '', departments: [], users: [] } }
}
async function loadRbac() {
  try {
    const [u, r, p] = await Promise.all([request('/admin/users'), request('/admin/roles'), request('/admin/permissions')])
    adminUsers.value = u
    roles.value = r
    permissions.value = p
  } catch (error) {
    adminUsers.value = []
  }
}
async function loadLeaveFlowDefinition() {
  try { leaveFlowDefinition.value = await request('/oa/approvals/flows/leave') } catch { leaveFlowDefinition.value = { name: '请假审批流', nodes: [] } }
}

async function sendChat() {
  if (!chatInput.value.trim()) return
  chatLoading.value = true
  try {
    const question = chatInput.value
    const response = await request('/ai/chat', { method: 'POST', body: JSON.stringify({ message: question }) })
    chatHistory.value.push({ question, response })
    chatInput.value = ''
    await scrollChatToBottom()
    await Promise.all([loadLeaves(), loadReimbursements(), loadApprovalTodos(), loadMeetings(), loadNotices(), loadTodayTodos()])
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    chatLoading.value = false
  }
}

async function createLeave() {
  try {
    await request('/oa/leaves', { method: 'POST', body: JSON.stringify(leaveForm.value) })
    leaveDialog.value.visible = false
    ElMessage.success('请假申请已提交，Flowable 流程已启动')
    await Promise.all([loadLeaves(), loadApprovalTodos()])
  } catch (error) { ElMessage.error(error.message) }
}
async function loadLeaves() {
  try { leaves.value = await request('/oa/leaves') } catch { leaves.value = [] }
}
async function createReimbursement() {
  try {
    await request('/oa/reimbursements', { method: 'POST', body: JSON.stringify(reimbursementForm.value) })
    reimbursementDialog.value.visible = false
    ElMessage.success('报销申请已提交，Flowable 流程已启动')
    await Promise.all([loadReimbursements(), loadApprovalTodos(), loadTodayTodos()])
  } catch (error) { ElMessage.error(error.message) }
}
async function loadReimbursements() {
  try { reimbursements.value = await request('/oa/reimbursements') } catch { reimbursements.value = [] }
}
async function loadApprovalTodos() {
  try { approvalTodos.value = await request('/oa/approvals/todo') } catch { approvalTodos.value = [] }
}
async function checkIn() {
  try {
    await request('/oa/attendance/check-in', { method: 'POST' })
    ElMessage.success('上班打卡成功')
    await Promise.all([loadAttendanceRecords(), loadTodayTodos()])
  } catch (error) { ElMessage.error(error.message) }
}
async function checkOut() {
  try {
    await request('/oa/attendance/check-out', { method: 'POST' })
    ElMessage.success('下班打卡成功')
    await Promise.all([loadAttendanceRecords(), loadTodayTodos()])
  } catch (error) { ElMessage.error(error.message) }
}
async function loadAttendanceRecords() {
  try { attendanceRecords.value = await request('/oa/attendance/records') } catch { attendanceRecords.value = [] }
}
async function createMeeting() {
  try {
    const [startTime, endTime] = meetingForm.value.timeRange || []
    await request('/oa/meetings', {
      method: 'POST',
      body: JSON.stringify({ ...meetingForm.value, startTime, endTime, timeRange: undefined })
    })
    meetingDialog.value.visible = false
    ElMessage.success('会议已创建')
    await Promise.all([loadMeetings(), loadTodayTodos()])
  } catch (error) { ElMessage.error(error.message) }
}
async function loadMeetings() {
  try { meetings.value = await request('/oa/meetings') } catch { meetings.value = [] }
}
async function createNotice() {
  try {
    await request('/oa/notices', { method: 'POST', body: JSON.stringify(noticeForm.value) })
    noticeDialog.value.visible = false
    ElMessage.success('公告已发布')
    await Promise.all([loadNotices(), loadTodayTodos()])
  } catch (error) { ElMessage.error(error.message) }
}
async function loadNotices() {
  try { notices.value = await request('/oa/notices') } catch { notices.value = [] }
}
async function loadTodayTodos() {
  try { todayTodos.value = await request('/oa/todos/today') } catch { todayTodos.value = { approvalCount: 0, meetingCount: 0, noticeCount: 0, attendanceExceptionCount: 0, items: [] } }
}
function openCreateDepartment() {
  departmentDialog.value = { visible: true, mode: 'create', id: null }
  departmentForm.value = { name: '', parentId: organization.value.departments[0]?.id || null, managerUserId: null }
}
function openEditDepartment(row) {
  const manager = organization.value.users.find(user => user.displayName === row.manager)
  departmentDialog.value = { visible: true, mode: 'edit', id: row.id }
  departmentForm.value = { name: row.name, parentId: row.parentId, managerUserId: manager?.id || null }
}
async function saveDepartment() {
  try {
    if (departmentDialog.value.mode === 'create') {
      await request('/org/departments', { method: 'POST', body: JSON.stringify(departmentForm.value) })
    } else {
      await request(`/org/departments/${departmentDialog.value.id}`, { method: 'PUT', body: JSON.stringify(departmentForm.value) })
    }
    departmentDialog.value.visible = false
    ElMessage.success('部门已保存')
    await Promise.all([loadOrganization(), loadRbac()])
  } catch (error) { ElMessage.error(error.message) }
}
async function deleteDepartment(row) {
  try {
    await ElMessageBox.confirm(`确认删除部门 ${row.name}？`, '删除部门', { type: 'warning' })
    await request(`/org/departments/${row.id}`, { method: 'DELETE' })
    ElMessage.success('部门已删除')
    await Promise.all([loadOrganization(), loadRbac()])
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || error)
  }
}
function resetFlowDesigner() {
  flowDesignerForm.value = {
    name: leaveFlowDefinition.value.name || '请假审批流',
    nodes: (leaveFlowDefinition.value.nodes || []).map((node, index) => ({
      ...node,
      assigneeType: 'ROLE',
      assigneeValue: normalizeRoleValue(node),
      localId: `${node.nodeId || 'node'}_${Date.now()}_${index}`
    }))
  }
  if (flowDesignerForm.value.nodes.length === 0) {
    flowDesignerForm.value.nodes = [
      { localId: `node_${Date.now()}_1`, nodeId: 'managerApproval', name: '部门负责人审批', assigneeType: 'ROLE', assigneeValue: 'DEPARTMENT_MANAGER' },
      { localId: `node_${Date.now()}_2`, nodeId: 'hrApproval', name: 'HR 审批', assigneeType: 'ROLE', assigneeValue: 'DEPARTMENT_MANAGER' }
    ]
  }
  selectedFlowNodeIndex.value = 0
}
function addFlowNode() {
  flowDesignerForm.value.nodes.push({
    localId: `node_${Date.now()}`,
    nodeId: `approvalNode${flowDesignerForm.value.nodes.length + 1}`,
    name: `审批节点${flowDesignerForm.value.nodes.length + 1}`,
    assigneeType: 'ROLE',
    assigneeValue: roles.value[0]?.code || 'DEPARTMENT_MANAGER'
  })
  selectedFlowNodeIndex.value = flowDesignerForm.value.nodes.length - 1
}
function moveFlowNode(offset) {
  const current = selectedFlowNodeIndex.value
  const target = current + offset
  if (target < 0 || target >= flowDesignerForm.value.nodes.length) return
  const nodes = flowDesignerForm.value.nodes
  const item = nodes.splice(current, 1)[0]
  nodes.splice(target, 0, item)
  selectedFlowNodeIndex.value = target
}
function removeFlowNode() {
  if (flowDesignerForm.value.nodes.length <= 1) return
  flowDesignerForm.value.nodes.splice(selectedFlowNodeIndex.value, 1)
  selectedFlowNodeIndex.value = Math.max(0, selectedFlowNodeIndex.value - 1)
}
async function saveFlowDesigner() {
  flowDesignerSaving.value = true
  try {
    const payload = {
      name: flowDesignerForm.value.name,
      nodes: flowDesignerForm.value.nodes.map((node, index) => ({
        nodeId: node.nodeId || `approvalNode${index + 1}`,
        name: node.name,
        assigneeType: 'ROLE',
        assigneeValue: node.assigneeValue
      }))
    }
    leaveFlowDefinition.value = await request('/oa/approvals/flows/leave', { method: 'PUT', body: JSON.stringify(payload) })
    resetFlowDesigner()
    ElMessage.success('流程已保存并部署，新请假申请会使用新版本')
  } catch (error) { ElMessage.error(error.message) } finally { flowDesignerSaving.value = false }
}
async function approveTask(task, approved) {
  try {
    await request(`/oa/approvals/tasks/${task.taskId}`, {
      method: 'POST',
      body: JSON.stringify({ approved, comment: approvalComments.value[task.taskId] || '' })
    })
    delete approvalComments.value[task.taskId]
    ElMessage.success(approved ? '审批已通过' : '审批已驳回')
    await Promise.all([loadLeaves(), loadReimbursements(), loadApprovalTodos(), loadTodayTodos()])
  } catch (error) { ElMessage.error(error.message) }
}
async function openApprovalRecordsByTask(task) {
  if (task.reimbursement?.id) {
    approvalRecordDialog.value = { visible: true, leaveId: task.reimbursement.id }
    approvalRecords.value = await request(`/oa/approvals/REIMBURSEMENT/${task.reimbursement.id}/records`)
    return
  }
  if (task.leave?.id) {
    await openApprovalRecords(task.leave)
  }
}
async function openApprovalRecords(leave) {
  const leaveId = leave?.id
  if (!leaveId) return
  try {
    approvalRecordDialog.value = { visible: true, leaveId }
    approvalRecords.value = await request(`/oa/approvals/leaves/${leaveId}/records`)
  } catch (error) { ElMessage.error(error.message) }
}
async function openApprovalFlow(leave) {
  const leaveId = leave?.id
  if (!leaveId) return
  try {
    approvalFlowDialog.value = { visible: true, leave }
    approvalRecords.value = await request(`/oa/approvals/leaves/${leaveId}/records`)
  } catch (error) { ElMessage.error(error.message) }
}
function openCreateUser() {
  userDialog.value = { visible: true, mode: 'create', id: null }
  userForm.value = { username: '', password: '123456', displayName: '', departmentId: organization.value.departments[0]?.id || null, roleIds: [], enabled: 1 }
}
function openEditUser(row) {
  userDialog.value = { visible: true, mode: 'edit', id: row.id }
  userForm.value = { username: row.username, password: '', displayName: row.displayName, departmentId: organization.value.departments.find(d => d.name === row.departmentName)?.id || null, roleIds: (row.roles || []).map(r => r.id), enabled: row.enabled }
}
async function saveUser() {
  try {
    if (userDialog.value.mode === 'create') {
      await request('/admin/users', { method: 'POST', body: JSON.stringify(userForm.value) })
    } else {
      await request(`/admin/users/${userDialog.value.id}`, { method: 'PUT', body: JSON.stringify(userForm.value) })
    }
    userDialog.value.visible = false
    ElMessage.success('用户已保存')
    await Promise.all([loadRbac(), loadOrganization()])
  } catch (error) { ElMessage.error(error.message) }
}
function openPassword(row) {
  passwordDialog.value = { visible: true, id: row.id }
  passwordForm.value = { password: '123456' }
}
async function savePassword() {
  try {
    await request(`/admin/users/${passwordDialog.value.id}/password`, { method: 'PUT', body: JSON.stringify(passwordForm.value) })
    passwordDialog.value.visible = false
    ElMessage.success('密码已修改')
  } catch (error) { ElMessage.error(error.message) }
}
async function deleteUser(row) {
  try {
    await ElMessageBox.confirm(`确认删除用户 ${row.username}？`, '删除用户', { type: 'warning' })
    await request(`/admin/users/${row.id}`, { method: 'DELETE' })
    ElMessage.success('用户已删除')
    await Promise.all([loadRbac(), loadOrganization()])
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || error)
  }
}

function openCreateRole() {
  roleDialog.value = { visible: true, mode: 'create', id: null }
  roleForm.value = { code: '', name: '', description: '', permissionIds: [] }
}
function openEditRole(row) {
  roleDialog.value = { visible: true, mode: 'edit', id: row.id }
  roleForm.value = { code: row.code, name: row.name, description: row.description, permissionIds: (row.permissions || []).map(p => p.id) }
}
function selectRole(row) {
  openEditRole(row)
}
async function saveRole() {
  try {
    if (roleDialog.value.mode === 'create') {
      await request('/admin/roles', { method: 'POST', body: JSON.stringify(roleForm.value) })
    } else {
      await request(`/admin/roles/${roleDialog.value.id}`, { method: 'PUT', body: JSON.stringify(roleForm.value) })
    }
    roleDialog.value.visible = false
    ElMessage.success('角色已保存')
    await loadRbac()
  } catch (error) { ElMessage.error(error.message) }
}
async function deleteRole(row) {
  try {
    await ElMessageBox.confirm(`确认删除角色 ${row.name}？`, '删除角色', { type: 'warning' })
    await request(`/admin/roles/${row.id}`, { method: 'DELETE' })
    ElMessage.success('角色已删除')
    await loadRbac()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || error)
  }
}

async function refreshAll() {
  await Promise.all([checkHealth(), loadCurrentUser(), loadMilvusStatus(), loadOrganization(), loadRbac(), loadLeaveFlowDefinition(), loadLeaves(), loadReimbursements(), loadApprovalTodos(), loadAttendanceRecords(), loadMeetings(), loadNotices(), loadTodayTodos()])
  resetFlowDesigner()
}

onMounted(refreshAll)
</script>
