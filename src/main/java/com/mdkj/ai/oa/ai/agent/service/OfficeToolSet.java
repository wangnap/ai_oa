package com.mdkj.ai.oa.ai.agent.service;

import com.mdkj.ai.oa.oa.leave.dto.CreateLeaveRequest;
import com.mdkj.ai.oa.oa.leave.dto.LeaveResponse;
import com.mdkj.ai.oa.oa.leave.service.LeaveService;
import com.mdkj.ai.oa.oa.meeting.dto.CreateMeetingRequest;
import com.mdkj.ai.oa.oa.meeting.dto.MeetingResponse;
import com.mdkj.ai.oa.oa.meeting.service.MeetingService;
import com.mdkj.ai.oa.oa.notice.dto.CreateNoticeRequest;
import com.mdkj.ai.oa.oa.notice.dto.NoticeResponse;
import com.mdkj.ai.oa.oa.notice.service.NoticeService;
import com.mdkj.ai.oa.oa.reimbursement.dto.CreateReimbursementRequest;
import com.mdkj.ai.oa.oa.reimbursement.dto.ReimbursementResponse;
import com.mdkj.ai.oa.oa.reimbursement.service.ReimbursementService;
import com.mdkj.ai.oa.oa.task.dto.CreateTaskRequest;
import com.mdkj.ai.oa.oa.task.dto.TaskResponse;
import com.mdkj.ai.oa.oa.task.service.TaskService;
import com.mdkj.ai.oa.oa.todo.dto.TodoSummaryResponse;
import com.mdkj.ai.oa.oa.todo.service.TodoService;
import com.mdkj.ai.oa.ai.rag.dto.RagQueryRequest;
import com.mdkj.ai.oa.ai.rag.dto.RagQueryResponse;
import com.mdkj.ai.oa.ai.rag.service.KnowledgeBaseService;
import com.mdkj.ai.oa.user.dto.DepartmentResponse;
import com.mdkj.ai.oa.user.dto.OrganizationResponse;
import com.mdkj.ai.oa.user.dto.UserResponse;
import com.mdkj.ai.oa.user.service.OrganizationService;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Component
public class OfficeToolSet {

    private final LeaveService leaveService;
    private final TaskService taskService;
    private final ReimbursementService reimbursementService;
    private final MeetingService meetingService;
    private final NoticeService noticeService;
    private final TodoService todoService;
    private final OrganizationService organizationService;
    private final KnowledgeBaseService knowledgeBaseService;
    private final DocumentAssistant documentAssistant;
    private final TaskPlanningAssistant taskPlanningAssistant;
    private final ReactTraceRecorder traceRecorder;

    public OfficeToolSet(
            LeaveService leaveService,
            TaskService taskService,
            ReimbursementService reimbursementService,
            MeetingService meetingService,
            NoticeService noticeService,
            TodoService todoService,
            OrganizationService organizationService,
            KnowledgeBaseService knowledgeBaseService,
            DocumentAssistant documentAssistant,
            TaskPlanningAssistant taskPlanningAssistant,
            ReactTraceRecorder traceRecorder
    ) {
        this.leaveService = leaveService;
        this.taskService = taskService;
        this.reimbursementService = reimbursementService;
        this.meetingService = meetingService;
        this.noticeService = noticeService;
        this.todoService = todoService;
        this.organizationService = organizationService;
        this.knowledgeBaseService = knowledgeBaseService;
        this.documentAssistant = documentAssistant;
        this.taskPlanningAssistant = taskPlanningAssistant;
        this.traceRecorder = traceRecorder;
    }

    @Tool("请假协同：创建请假申请并发起请假审批流程。用户明确提出请假时使用。")
    public String createLeaveRequest(
            @P("Number of leave days. Use 1 if the user did not specify.") int days,
            @P("Leave reason summarized from the user request.") String reason
    ) {
        traceRecorder.add("ACTION", "Tool Agent", "准备发起请假流程：天数=" + days + "，原因=" + reason);
        String rule = queryKnowledge("请假制度 审批规则 请假要求");
        LeaveResponse response = leaveService.create(new CreateLeaveRequest(days, reason), null);
        String result = "请假申请已发起。申请ID=" + response.getId() + "，天数=" + response.getDays() + "，状态=" + response.getStatus() + "。规则参考：" + rule;
        traceRecorder.add("OBSERVATION", "Tool Agent", "请假流程创建成功：申请ID=" + response.getId() + "，当前状态=" + response.getStatus());
        return result;
    }

    @Tool("报销协同：创建报销申请并发起报销审批流程。用户提出报销、费用申请时使用。")
    public String createReimbursementRequest(
            @P("报销金额，只保留数字，例如 320.50") String amount,
            @P("费用类型，例如 餐饮、交通、住宿、办公用品、差旅") String expenseType,
            @P("报销事由，概括用户描述") String reason
    ) {
        traceRecorder.add("ACTION", "Tool Agent", "准备发起报销流程：金额=" + amount + "，类型=" + expenseType + "，事由=" + reason);
        String rule = queryKnowledge("报销制度 费用标准 票据要求 " + expenseType);
        ReimbursementResponse response = reimbursementService.create(
                new CreateReimbursementRequest(new BigDecimal(amount), expenseType, reason),
                null
        );
        String result = "报销申请已发起。申请ID=" + response.getId() + "，金额=" + response.getAmount() + "，类型=" + response.getExpenseType() + "，状态=" + response.getStatus() + "。规则参考：" + rule;
        traceRecorder.add("OBSERVATION", "Tool Agent", "报销流程创建成功：申请ID=" + response.getId() + "，当前状态=" + response.getStatus());
        return result;
    }

    @Tool("创建任务。当前任务管理是辅助协作模块，不属于核心审批流程。")
    public String createTask(
            @P("Task title") String title,
            @P("Task description") String description,
            @P("Assignee name. Use unassigned if missing.") String assignee,
            @P("Due date in yyyy-MM-dd format. Leave empty if missing.") String dueDate
    ) {
        traceRecorder.add("ACTION", "Tool Agent", "准备创建任务：标题=" + title + "，负责人=" + assignee + "，截止日期=" + dueDate);
        LocalDate parsedDueDate = null;
        if (dueDate != null && !dueDate.trim().isEmpty()) {
            parsedDueDate = LocalDate.parse(dueDate);
        }
        TaskResponse response = taskService.create(new CreateTaskRequest(title, description, assignee, parsedDueDate), null);
        String result = "任务已创建。id=" + response.getId() + "，标题=" + response.getTitle() + "，状态=" + response.getStatus();
        traceRecorder.add("OBSERVATION", "Tool Agent", "任务创建成功：任务ID=" + response.getId() + "，状态=" + response.getStatus());
        return result;
    }

    @Tool("日程会议协同：创建会议日程。只在用户要安排会议、创建日程、邀请参会人时使用。")
    public String createMeeting(
            @P("会议主题") String title,
            @P("会议说明或议程，可为空") String description,
            @P("开始时间，格式 yyyy-MM-ddTHH:mm:ss") String startTime,
            @P("结束时间，格式 yyyy-MM-ddTHH:mm:ss") String endTime,
            @P("会议地点，可为空") String location,
            @P("参会人，逗号分隔，可写部门或人员") String participants
    ) {
        traceRecorder.add("ACTION", "Tool Agent", "准备创建会议：主题=" + title + "，时间=" + startTime + " 至 " + endTime + "，参会人=" + participants);
        MeetingResponse response = meetingService.create(new CreateMeetingRequest(
                title,
                description,
                LocalDateTime.parse(startTime),
                LocalDateTime.parse(endTime),
                location,
                participants
        ), null);
        String result = "会议已创建。id=" + response.getId() + "，主题=" + response.getTitle() + "，时间=" + response.getStartTime() + " 至 " + response.getEndTime();
        traceRecorder.add("OBSERVATION", "Tool Agent", "会议创建成功：会议ID=" + response.getId() + "，主题=" + response.getTitle());
        return result;
    }

    @Tool("公告协同：生成并发布公告。管理员要求发布通知、公告时使用。")
    public String publishNotice(
            @P("公告标题") String title,
            @P("公告正文") String content,
            @P("发布范围，例如 全员、技术部、财务部") String scope
    ) {
        traceRecorder.add("ACTION", "Tool Agent", "准备发布公告：标题=" + title + "，范围=" + scope);
        NoticeResponse response = noticeService.create(new CreateNoticeRequest(title, content, scope), null);
        String result = "公告已发布。id=" + response.getId() + "，标题=" + response.getTitle() + "，范围=" + response.getScope();
        traceRecorder.add("OBSERVATION", "Tool Agent", "公告发布成功：公告ID=" + response.getId() + "，范围=" + response.getScope());
        return result;
    }

    @Tool("待办协同：汇总当前用户今天要处理的审批、会议、公告和考勤异常。不要用它创建会议。")
    public String summarizeTodayTodos() {
        traceRecorder.add("ACTION", "Tool Agent", "查询并汇总当前用户今日待办。");
        TodoSummaryResponse summary = todoService.today(null);
        String result = "今日待办：审批" + summary.getApprovalCount()
                + "项，会议" + summary.getMeetingCount()
                + "项，公告" + summary.getNoticeCount()
                + "项，考勤异常" + summary.getAttendanceExceptionCount()
                + "项。明细：" + summary.getItems().stream()
                .map(item -> "[" + item.getType() + "]" + item.getTitle() + " " + item.getDescription())
                .collect(Collectors.joining("；"));
        traceRecorder.add("OBSERVATION", "Tool Agent", "待办汇总完成：审批" + summary.getApprovalCount() + "项，会议" + summary.getMeetingCount() + "项，公告" + summary.getNoticeCount() + "项。");
        return result;
    }

    @Tool("组织查询协同：查询部门、用户、负责人、角色等组织信息。")
    public String queryOrganization(@P("用户问题，例如 技术部负责人是谁、张三在哪个部门") String question) {
        traceRecorder.add("ACTION", "Tool Agent", "查询组织架构信息：" + question);
        OrganizationResponse organization = organizationService.getOrganization();
        String departments = organization.getDepartments().stream()
                .map(this::departmentText)
                .collect(Collectors.joining("；"));
        String users = organization.getUsers().stream()
                .map(this::userText)
                .collect(Collectors.joining("；"));
        String result = "组织信息问题：" + question + "。部门：" + departments + "。用户：" + users;
        traceRecorder.add("OBSERVATION", "Tool Agent", "组织查询完成：部门" + organization.getDepartments().size() + "个，用户" + organization.getUsers().size() + "个。");
        return result;
    }

    @Tool("RAG规则增强：检索制度、流程规则、历史资料和模板。只在处理请假、报销、审批、会议、公告时需要规则上下文时使用。")
    public String queryKnowledge(@P("User's knowledge question") String question) {
        traceRecorder.add("ACTION", "RAG Agent", "检索办公规则和制度资料：" + question);
        RagQueryResponse response = knowledgeBaseService.query(new RagQueryRequest(question, 3));
        traceRecorder.add("OBSERVATION", "RAG Agent", "RAG 检索完成，已返回规则增强上下文。");
        return response.getAnswer();
    }

    @Tool("内容生成协同：生成公告草稿、会议议程、会议纪要、审批摘要、待办摘要。不要生成周报。")
    public String generateOfficeContent(@P("内容主题或原始材料") String topic) {
        traceRecorder.add("ACTION", "Document Agent", "生成办公内容：" + topic);
        String result = documentAssistant.draft(topic);
        traceRecorder.add("OBSERVATION", "Document Agent", "办公内容生成完成。");
        return result;
    }

    @Tool("任务规划 Agent：拆解复杂办公需求，适用于会议筹备、公告发布、审批处理计划。")
    public String planOfficeWork(@P("Complex request to decompose") String request) {
        traceRecorder.add("ACTION", "TaskPlanning Agent", "拆解复杂办公需求：" + request);
        String result = taskPlanningAssistant.plan(request);
        traceRecorder.add("OBSERVATION", "TaskPlanning Agent", "任务规划完成。");
        return result;
    }

    private String departmentText(DepartmentResponse department) {
        return department.getName() + "，负责人：" + (department.getManager() == null ? "未设置" : department.getManager());
    }

    private String userText(UserResponse user) {
        return user.getDisplayName() + "(" + user.getUsername() + ")，部门：" + user.getDepartmentName() + "，角色：" + user.getRole();
    }
}
