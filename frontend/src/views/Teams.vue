<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <h2>团队管理</h2>
        <p v-if="userStore.userType === 'student'">管理学生团队，分配项目任务</p>
        <p v-else>查看和管理您指导的学生团队</p>
      </div>
      <div class="header-actions" v-if="userStore.userType === 'student'">
        <el-button type="primary" @click="showCreateDialog">
          <el-icon><Plus /></el-icon>
          创建团队
        </el-button>
      </div>
    </div>
    
    <div class="page-content">
      <!-- 搜索和筛选 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索团队名称"
          :prefix-icon="Search"
          clearable
          @input="handleSearch"
          class="search-input"
        />
         <!-- 学生端操作按钮 -->
         <template v-if="userStore.userType === 'student'">
           <el-button type="primary" @click="openCreateDialog">
             <el-icon><Plus /></el-icon>
             创建团队
           </el-button>
           <el-button type="success" @click="joinTeamDialogVisible = true">
             <el-icon><User /></el-icon>
             加入团队
           </el-button>
           <!-- <el-button type="info" @click="searchAllTeams">
             <el-icon><Search /></el-icon>
             搜索所有团队
           </el-button> -->
           <el-button type="warning" @click="showJoinRequestsManagement">
             <el-icon><Document /></el-icon>
             申请管理
           </el-button>
         </template>
         <!-- 老师端操作按钮 -->
         <template v-else>
           <el-button type="info" @click="searchAllTeams">
             <el-icon><Search /></el-icon>
             搜索所有团队
           </el-button>
         </template>
         <el-button @click="loadTeams">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
      
      <!-- 团队列表 -->
      <div class="teams-grid">
        <div
          v-for="team in teams"
          :key="team.id"
          class="team-card"
          @click="viewTeamDetail(team)"
        >
          <div class="team-header">
            <div class="team-title">
            <h3>{{ team.teamName }}</h3>
              <el-tag v-if="userRoles[team.id]" :type="getRoleTagType(userRoles[team.id])" size="small">
                {{ userRoles[team.id] }}
              </el-tag>
            </div>
            <el-dropdown @command="(command) => handleTeamAction(command, team)">
              <el-button type="text" @click.stop>
                <el-icon><MoreFilled /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <!-- 只有CEO可以编辑团队 -->
                  <el-dropdown-item v-if="canManageTeam(team)" command="edit">
                    <el-icon><Edit /></el-icon>
                    编辑
                  </el-dropdown-item>
                  <!-- 只有CEO可以分配职务 -->
                  <el-dropdown-item v-if="canManageTeam(team)" command="assignRoles">
                    <el-icon><User /></el-icon>
                    分配职务
                  </el-dropdown-item>
                   <!-- 只有CEO可以解散团队 -->
                   <el-dropdown-item v-if="canDissolveTeam(team)" command="delete" divided>
                    <el-icon><Delete /></el-icon>
                     解散团队
                   </el-dropdown-item>
                  <!-- 普通成员只能退出团队 -->
                  <el-dropdown-item v-if="!canManageTeam(team)" command="leave" divided>
                    <el-icon><Delete /></el-icon>
                    退出团队
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
          
          <div class="team-info">
            <div class="info-item">
              <el-icon><Calendar /></el-icon>
              <span>创建时间：{{ formatDate(team.createdAt) }}</span>
            </div>
            <div class="info-item">
              <el-icon><User /></el-icon>
              <span>成员数量：{{ team.studentCount }} 人</span>
            </div>
            <div class="info-item">
              <el-icon><FolderOpened /></el-icon>
              <span>项目数量：{{ team.projectCount }} 个</span>
            </div>
          </div>
          
          <div class="team-actions">
             <!-- 学生端操作 -->
             <template v-if="userStore.userType === 'student'">
               <!-- 只有CEO可以管理团队 -->
               <template v-if="canManageTeam(team)">
            <el-button size="small" @click.stop="viewTeamDetail(team)">
              查看详情
            </el-button>
                 <el-button size="small" type="primary" @click.stop="assignRoles(team)">
                   分配职务
            </el-button>
                 <el-button size="small" type="success" @click.stop="openInviteCodeDialog(team)">
                   邀请码
                 </el-button>
                 <el-button size="small" type="warning" @click.stop="manageMembers(team)">
                   成员管理
                 </el-button>
                 <!-- 只有CEO可以解散团队 -->
                 <el-button v-if="canDissolveTeam(team)" size="small" type="danger" @click.stop="handleDissolveTeam(team)">
                   解散团队
                 </el-button>
                 <!-- 只有CEO可以设置可搜索性 -->
                 <el-button v-if="canManageTeam(team)" size="small" :type="team.isSearchable ? 'success' : 'danger'" @click.stop="toggleTeamSearchable(team)">
                   {{ team.isSearchable ? '可搜索' : '不可搜索' }}
                 </el-button>
               </template>
               <!-- 普通成员只能查看和退出 -->
               <template v-else-if="isInTeam(team)">
               <el-button size="small" @click.stop="viewTeamDetail(team)">
                 查看详情
               </el-button>
               <el-button size="small" type="danger" @click.stop="leaveTeam(team)">
                 退出团队
               </el-button>
             </template>
             <!-- 不在团队中的用户，根据申请状态显示不同按钮 -->
             <template v-else>
               <el-button 
                 v-if="hasPendingRequest(team)" 
                 size="small" 
                 type="warning" 
                 disabled
               >
                 申请中
               </el-button>
               <el-button 
                 v-else 
                 size="small" 
                 type="primary" 
                 @click.stop="requestJoinTeam(team)"
               >
                 申请加入
               </el-button>
             </template>
             </template>
             
             <!-- 老师端操作 -->
             <template v-else>
               <el-button size="small" @click.stop="viewTeamDetail(team)">
                 查看详情
               </el-button>
               <el-button size="small" type="primary" @click.stop="viewTeamProjects(team)">
                 查看项目
               </el-button>
               <el-button size="small" type="success" @click.stop="viewTeamModules(team)">
                 查看模块
               </el-button>
             </template>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <el-empty v-if="teams.length === 0 && !loading" description="暂无团队数据" />
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="3" animated />
      </div>
     </div>
     
     <!-- 搜索团队列表 -->
     <div v-if="showSearchTeams" class="search-teams-section">
       <div class="section-header">
         <h3>可搜索的团队</h3>
         <el-button @click="showSearchTeams = false">返回我的团队</el-button>
       </div>
       
       <div class="teams-grid">
         <div
           v-for="team in searchableTeams"
           :key="team.id"
           class="team-card searchable-team-card"
         >
           <div class="team-header">
             <div class="team-title">
               <h3>{{ team.teamName }}</h3>
               <el-tag type="info" size="small">可搜索</el-tag>
             </div>
           </div>
           
           <div class="team-info">
             <div class="info-item">
               <el-icon><Calendar /></el-icon>
               <span>创建时间：{{ formatDate(team.createdAt) }}</span>
             </div>
             <div class="info-item">
               <el-icon><User /></el-icon>
               <span>成员数量：{{ team.studentCount }} 人</span>
             </div>
             <div class="info-item">
               <el-icon><FolderOpened /></el-icon>
               <span>项目数量：{{ team.projectCount }} 个</span>
             </div>
           </div>
           
           <div class="team-actions">
             <el-button size="small" @click.stop="requestJoinTeam(team)">
               申请加入
             </el-button>
           </div>
         </div>
       </div>
       
       <!-- 搜索团队空状态 -->
       <el-empty v-if="searchableTeams.length === 0 && !searchLoading" description="暂无可搜索的团队" />
       
       <!-- 搜索团队加载状态 -->
       <div v-if="searchLoading" class="loading-container">
        <el-skeleton :rows="3" animated />
      </div>
    </div>
    
    <!-- 创建/编辑团队对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑团队' : '创建团队'"
      width="500px"
      @close="resetForm"
    >
      <el-form
        ref="teamFormRef"
        :model="teamForm"
        :rules="teamRules"
        label-width="100px"
      >
        <el-form-item label="团队名称" prop="teamName">
          <el-input
            v-model="teamForm.teamName"
            placeholder="请输入团队名称"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        
        <!-- 只在创建时显示 -->
        <template v-if="!isEdit">
          <el-form-item label="指导老师" prop="teacherId">
            <el-select
              v-model="teamForm.teacherId"
              placeholder="选择指导老师"
              filterable
              style="width: 100%"
            >
              <el-option
                v-for="teacher in teacherOptions"
                :key="teacher.id"
                :label="`${teacher.name}`"
                :value="teacher.id"
              />
            </el-select>
          </el-form-item>
          
          <el-form-item label="是否可搜索">
            <el-switch
              v-model="teamForm.isSearchable"
              active-text="可搜索"
              inactive-text="不可搜索"
            />
            <div class="form-tip">
              设为可搜索后，其他用户可以搜索并申请加入此团队
            </div>
          </el-form-item>
        </template>
        
        <!-- 编辑时显示可搜索设置 -->
        <template v-if="isEdit">
          <el-form-item label="是否可搜索">
            <el-switch
              v-model="teamForm.isSearchable"
              active-text="可搜索"
              inactive-text="不可搜索"
            />
            <div class="form-tip">
              设为可搜索后，其他用户可以搜索并申请加入此团队
            </div>
          </el-form-item>
        </template>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          {{ isEdit ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 分配职务对话框 -->
    <el-dialog
      v-model="roleAssignDialogVisible"
      title="分配职务"
      width="800px"
    >
      <div class="role-assignment">
        <div class="role-description">
          <el-alert
            title="职务说明"
            type="info"
            :closable="false"
            show-icon
          >
            <template #default>
              <div class="role-list">
                <div><strong>总经理CEO</strong>：负责项目摘要和总体分工安排</div>
                <div><strong>财务总监CFO</strong>：财务及股权</div>
                <div><strong>人资总监CHO</strong>：团队管理</div>
                <div><strong>运营总监COO</strong>：发展战略</div>
                <div><strong>技术总监CTO</strong>：产品及竞品</div>
                <div><strong>信息总监CIO</strong>：政策背景，行业发展</div>
                <div><strong>市场总监CMO</strong>：商业模式，市场营销</div>
                <div><strong>产品总监CPO</strong>：产品与服务</div>
                <div><strong>数据总监CDO</strong>：市场分析</div>
                <div><strong>安全总监CSO</strong>：生产管理</div>
                <div><strong>行政总监CAO</strong>：社会效益，个人成长</div>
                <div><strong>风险总监CRO</strong>：风险管理</div>
          </div>
            </template>
          </el-alert>
        </div>
        
        <!-- 成员列表 -->
        <div class="member-list-section">
          <h4>团队成员职务分配</h4>
          <el-table :data="currentTeamMembers" style="width: 100%">
            <el-table-column prop="realName" label="姓名" />
            <el-table-column prop="stdno" label="学号" />
            <el-table-column prop="role" label="当前职务" />
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-select
                  v-model="row.role"
                  placeholder="选择职务"
                  size="small"
                  style="width: 150px; margin-right: 10px;"
                  @change="updateMemberRole(row)"
                  :disabled="row.role === '总经理CEO'"
                >
                  <el-option 
                    v-if="row.role !== '总经理CEO'"
                    label="总经理CEO" 
                    value="总经理CEO" 
                    disabled
                  />
                  <el-option label="财务总监CFO" value="财务总监CFO" />
                  <el-option label="人资总监CHO" value="人资总监CHO" />
                  <el-option label="运营总监COO" value="运营总监COO" />
                  <el-option label="技术总监CTO" value="技术总监CTO" />
                  <el-option label="信息总监CIO" value="信息总监CIO" />
                  <el-option label="市场总监CMO" value="市场总监CMO" />
                  <el-option label="产品总监CPO" value="产品总监CPO" />
                  <el-option label="数据总监CDO" value="数据总监CDO" />
                  <el-option label="安全总监CSO" value="安全总监CSO" />
                  <el-option label="行政总监CAO" value="行政总监CAO" />
                  <el-option label="风险总监CRO" value="风险总监CRO" />
                </el-select>
                <el-button
                  v-if="row.role !== '总经理CEO'"
                  size="small"
                  type="danger"
                  @click="removeMember(row)"
                >
                  移除
                </el-button>
                <div v-else style="display: flex; flex-direction: column; gap: 5px;">
                  <span style="color: #909399; font-size: 12px;">
                    CEO不可移除
                  </span>
                  <el-button
                    v-if="canTransferCEO(row)"
                    size="small"
                    type="primary"
                    @click="transferCEO(row)"
                  >
                    转移CEO
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>
    
    <!-- 邀请码对话框 -->
    <el-dialog
      v-model="inviteCodeDialogVisible"
      title="生成邀请码"
      width="500px"
    >
      <div class="invite-code-section">
        <el-alert
          title="邀请码说明"
          type="info"
          :closable="false"
          show-icon
        >
          <template #default>
            <div>
              <p>• 邀请码有效期为24小时</p>
              <p>• 每个邀请码只能使用一次</p>
            </div>
          </template>
        </el-alert>
        
        <div v-if="!currentInviteCode" class="generate-section">
          <el-button type="primary" @click="generateInviteCode" :loading="generateLoading">
            生成邀请码
          </el-button>
        </div>
        
        <div v-else class="invite-code-display">
          <h4>邀请码已生成</h4>
          <div class="code-display">
            <el-input
              :value="currentInviteCode"
              readonly
              size="large"
              class="code-input"
            >
              <template #append>
                <el-button @click="copyInviteCode">复制</el-button>
              </template>
            </el-input>
          </div>
          <div class="expire-info">
            <el-text type="warning">
              过期时间：{{ formatDateTime(currentInviteCodeExpires) }}
            </el-text>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="inviteCodeDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <!-- 加入团队对话框 -->
    <el-dialog
      v-model="joinTeamDialogVisible"
      title="通过邀请码加入团队"
      width="500px"
    >
      <div class="join-team-form">
        <el-form :model="joinTeamForm" label-width="100px">
          <el-form-item label="邀请码" required>
            <el-input
              v-model="joinTeamForm.inviteCode"
              placeholder="请输入8位邀请码"
              maxlength="8"
              style="width: 100%"
            />
          </el-form-item>
          
          <!-- <el-form-item label="选择职务" required>
            <el-select
              v-model="joinTeamForm.role"
              placeholder="选择职务"
              style="width: 100%"
            >
              <el-option label="总经理CEO" value="总经理CEO" />
              <el-option label="财务总监CFO" value="财务总监CFO" />
              <el-option label="人资总监CHO" value="人资总监CHO" />
              <el-option label="运营总监COO" value="运营总监COO" />
              <el-option label="技术总监CTO" value="技术总监CTO" />
              <el-option label="信息总监CIO" value="信息总监CIO" />
              <el-option label="市场总监CMO" value="市场总监CMO" />
              <el-option label="产品总监CPO" value="产品总监CPO" />
              <el-option label="数据总监CDO" value="数据总监CDO" />
              <el-option label="安全总监CSO" value="安全总监CSO" />
              <el-option label="行政总监CAO" value="行政总监CAO" />
              <el-option label="风险总监CRO" value="风险总监CRO" />
            </el-select>
          </el-form-item> -->
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="joinTeamDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="joinTeamLoading" @click="handleJoinTeam">
          加入团队
        </el-button>
      </template>
    </el-dialog>

    <!-- 成员管理对话框 -->
    <el-dialog v-model="memberManageDialogVisible" title="成员管理" width="800px">
      <div class="member-manage-content">
        <el-table :data="currentTeamMembers" style="width: 100%">
          <el-table-column prop="username" label="姓名" width="120" />
          <el-table-column prop="stdno" label="学号" width="120" />
          <el-table-column prop="role" label="职务" width="150">
            <template #default="{ row }">
              <el-tag :type="getRoleTagType(row.role)">{{ row.role }}</el-tag>
            </template>
          </el-table-column>
          <!-- <el-table-column prop="joinTime" label="加入时间" width="180">
            <template #default="{ row }">
              {{ formatDateTime(row.joinTime) }}
            </template>
          </el-table-column> -->
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button 
                size="small" 
                type="danger" 
                @click="kickMember(row)"
                :disabled="row.studentId === currentUserId"
              >
                踢出
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
       <template #footer>
         <div class="dialog-footer">
           <el-button @click="memberManageDialogVisible = false">关闭</el-button>
         </div>
       </template>
     </el-dialog>
     
     <!-- CEO转移对话框 -->
     <el-dialog v-model="transferCEODialogVisible" title="转移CEO职位" width="400px">
       <div class="transfer-ceo-content">
         <p style="margin-bottom: 20px;">请选择新的CEO：</p>
         <el-select
           v-model="selectedNewCEO"
           placeholder="选择新CEO"
           style="width: 100%"
           clearable
         >
           <el-option
             v-for="member in currentTeamMembers.filter(m => m.role !== '总经理CEO')"
             :key="member.id"
             :label="`${member.realName} (${member.stdno})`"
             :value="member.id"
           />
         </el-select>
       </div>
       
       <template #footer>
         <div class="dialog-footer">
           <el-button @click="transferCEODialogVisible = false">取消</el-button>
           <el-button type="primary" @click="confirmTransferCEO">确认转移</el-button>
         </div>
       </template>
     </el-dialog>
     
     <!-- 申请加入团队对话框 -->
     <el-dialog
       v-model="joinRequestDialogVisible"
       title="申请加入团队"
       width="500px"
     >
       <div class="join-request-form">
         <div class="team-info">
           <h4>申请加入团队：{{ currentTeam?.teamName }}</h4>
           <p>请填写申请理由，CEO将审核您的申请</p>
         </div>
         
         <el-form>
           <el-form-item label="申请理由" required>
             <el-input
               v-model="joinRequestMessage"
               type="textarea"
               :rows="4"
               placeholder="请说明您想加入该团队的原因..."
               maxlength="500"
               show-word-limit
             />
           </el-form-item>
         </el-form>
       </div>
       
       <template #footer>
         <el-button @click="joinRequestDialogVisible = false">取消</el-button>
         <el-button type="primary" @click="submitJoinRequest">提交申请</el-button>
       </template>
     </el-dialog>
     
     <!-- 申请管理对话框 -->
     <el-dialog
       v-model="joinRequestManagementVisible"
       title="申请管理"
       width="800px"
     >
       <div class="join-request-management">
         <el-table :data="allJoinRequests" v-loading="requestManagementLoading">
           <el-table-column prop="teamName" label="团队名称" width="150" />
           <el-table-column prop="studentName" label="申请人" width="120" />
           <el-table-column prop="studentStdno" label="学号" width="120" />
           <el-table-column prop="requestMessage" label="申请理由" show-overflow-tooltip />
           <el-table-column prop="status" label="状态" width="100">
             <template #default="{ row }">
               <el-tag :type="row.status === 'PENDING' ? 'warning' : row.status === 'APPROVED' ? 'success' : 'danger'">
                 {{ row.status === 'PENDING' ? '待审核' : row.status === 'APPROVED' ? '已通过' : '已拒绝' }}
               </el-tag>
             </template>
           </el-table-column>
           <el-table-column prop="requestedAt" label="申请时间" width="150">
             <template #default="{ row }">
               {{ formatDate(row.requestedAt) }}
             </template>
           </el-table-column>
           <el-table-column label="操作" width="150">
             <template #default="{ row }">
               <el-button 
                 v-if="row.status === 'PENDING'" 
                 size="small" 
                 type="success" 
                 @click="reviewJoinRequest(row, 'APPROVED')"
               >
                 通过
               </el-button>
               <el-button 
                 v-if="row.status === 'PENDING'" 
                 size="small" 
                 type="danger" 
                 @click="reviewJoinRequest(row, 'REJECTED')"
               >
                 拒绝
               </el-button>
             </template>
           </el-table-column>
         </el-table>
       </div>
       
       <template #footer>
         <el-button @click="joinRequestManagementVisible = false">关闭</el-button>
       </template>
     </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Search,
  Refresh,
  MoreFilled,
  Edit,
  User,
  Delete,
  Calendar,
  FolderOpened
} from '@element-plus/icons-vue'
import { getTeams, getMyTeams, createTeam, updateTeam, deleteTeam, removeStudentFromTeam, getTeamStudents, generateTeamInviteCode, joinTeamByInviteCode, removeTeamMember, dissolveTeam, getUserRoleInTeam, searchAllTeams as apiSearchAllTeams, searchTeamsByName as apiSearchTeamsByName, setTeamSearchable, createJoinRequest, getMyJoinRequests, getTeamJoinRequests, reviewJoinRequest as apiReviewJoinRequest, cancelJoinRequest as apiCancelJoinRequest, getTeamsByTeacherId, updateMemberRole as updateMemberRoleAPI, transferCEORole } from '@/api/team'
import { getStudents } from '@/api/student'
import { getTeachers } from '@/api/teacher'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'


// 初始化router和store
const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const teams = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const roleAssignDialogVisible = ref(false)
const inviteCodeDialogVisible = ref(false)
const joinTeamDialogVisible = ref(false)
const currentTeam = ref(null)
const currentTeamMembers = ref([])
const studentLoading = ref(false)
const studentOptions = ref([])
const teacherOptions = ref([])
const teacherLoading = ref(false)
const generateLoading = ref(false)
const joinTeamLoading = ref(false)

// 新增：搜索和申请相关
const showSearchTeams = ref(false)
const searchableTeams = ref([])
const searchLoading = ref(false)
const joinRequestDialogVisible = ref(false)
const joinRequestMessage = ref('')
const myJoinRequests = ref([])
const teamJoinRequests = ref([])
const joinRequestDialogVisible2 = ref(false)

// 申请管理相关
const joinRequestManagementVisible = ref(false)
const allJoinRequests = ref([])
const requestManagementLoading = ref(false)

// 邀请码相关
const currentInviteCode = ref('')
const currentInviteCodeExpires = ref(null)

// 加入团队表单
const joinTeamForm = reactive({
  inviteCode: ''
})

// 成员管理相关
const memberManageDialogVisible = ref(false)

// CEO转移相关
const transferCEODialogVisible = ref(false)
const selectedNewCEO = ref(null)

// 用户角色管理
const userRoles = ref({}) // 存储每个团队中用户的角色

// 当前用户ID
const currentUserId = computed(() => userStore.userId)

// 表单引用
const teamFormRef = ref()

// 团队表单数据
const teamForm = reactive({
  teamName: '',
  teacherId: null,
  isSearchable: true  // 默认可搜索
})

// 表单验证规则
const teamRules = {
  teamName: [
    { required: true, message: '请输入团队名称', trigger: 'blur' },
    { min: 2, max: 50, message: '团队名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  teacherId: [
    { required: true, message: '请选择指导老师', trigger: 'change' }
  ]
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 加载团队列表
const loadTeams = async () => {
  try {
    loading.value = true
    let response
    
    // 根据用户类型加载不同的团队数据
    if (userStore.userType === 'teacher') {
      // 老师端：获取自己指导的团队
      response = await getTeamsByTeacherId(userStore.userId)
    } else {
      // 学生端：获取自己参与的团队
      response = await getMyTeams()
    }
    
    console.log('teams', response.code)
    
    // 检查响应状态
    if (response.code === 200) {
      teams.value = response.data || []
      
      // 加载每个团队的用户角色（仅学生端需要）
      if (userStore.userType === 'student') {
        for (const team of teams.value) {
          try {
            const roleResponse = await getUserRoleInTeam(team.id)
            console.log(`团队 ${team.id} 角色响应:`, roleResponse)
            if (roleResponse.code === 200) {
              userRoles.value[team.id] = roleResponse.data
              console.log(`设置团队 ${team.id} 用户角色为:`, roleResponse.data)
            }
          } catch (error) {
            console.error(`获取团队 ${team.id} 用户角色失败:`, error)
            // 如果获取角色失败，默认为普通成员
            userRoles.value[team.id] = '无'
          }
        }
      } else {
        // 老师端：为所有团队设置角色为"指导老师"
        for (const team of teams.value) {
          userRoles.value[team.id] = '指导老师'
        }
      }
    } else {
      // 处理业务错误
      if (response.message && response.message.includes('用户未登录')) {
        ElMessage.error('用户未登录，请重新登录')
        // 可以在这里跳转到登录页面
        // router.push('/login')
      } else {
        ElMessage.error(response.message || '加载团队列表失败')
      }
      teams.value = []
    }
  } catch (error) {
    console.error('加载团队列表失败:', error)
    
    // 处理网络错误或服务器错误
    if (error.response) {
      const status = error.response.status
      if (status === 401) {
        ElMessage.error('用户未登录，请重新登录')
        // 可以在这里跳转到登录页面
        // router.push('/login')
      } else if (status === 403) {
        ElMessage.error('权限不足，无法访问团队列表')
      } else if (status >= 500) {
        ElMessage.error('服务器错误，请稍后重试')
      } else {
        ElMessage.error('加载团队列表失败: ' + (error.response.data?.message || error.message))
      }
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }
    
    teams.value = []
  } finally {
    loading.value = false
  }
}

// 加载教师列表
const loadTeachers = async () => {
  try {
    const response = await getTeachers()
    teacherOptions.value = response.data || []
  } catch (error) {
    ElMessage.error('加载教师列表失败')
  }
}

// 搜索团队
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    loadTeams()
    return
  }
  
  try {
    loading.value = true
    // 调用搜索API，只返回可搜索的团队
    const response = await apiSearchTeamsByName(searchKeyword.value.trim())
    if (response.code === 200) {
      teams.value = response.data || []
    } else {
      ElMessage.error(response.message || '搜索失败')
    }
  } catch (error) {
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

// 搜索所有可搜索的团队
const searchAllTeams = async () => {
  try {
    searchLoading.value = true
    const response = await apiSearchAllTeams()
    if (response.code === 200) {
      searchableTeams.value = response.data || []
      showSearchTeams.value = true
      // 加载我的申请数据，用于显示申请状态
      await loadMyJoinRequests()
    } else {
      ElMessage.error(response.message || '搜索失败')
    }
  } catch (error) {
    ElMessage.error('搜索失败')
  } finally {
    searchLoading.value = false
  }
}



// 显示创建对话框
const showCreateDialog = () => {
  isEdit.value = false
  dialogVisible.value = true
  resetForm()
}

// 重置表单
const resetForm = () => {
  teamForm.teamName = ''
  teamForm.teacherId = null
  teamForm.isSearchable = true  // 重置为可搜索
  if (teamFormRef.value) {
    teamFormRef.value.resetFields()
  }
}

// 处理提交
const handleSubmit = async () => {
  if (!teamFormRef.value) return
  
  try {
    const valid = await teamFormRef.value.validate()
    if (!valid) return
    
    submitLoading.value = true
    
    if (isEdit.value) {
      await updateTeam(currentTeam.value.id, teamForm)
      ElMessage.success('团队更新成功')
    } else {
      // 创建团队时使用当前用户ID作为创建者
      const createData = {
        ...teamForm,
        creatorStudentId: currentUserId.value
      }
      await createTeam(createData)
      ElMessage.success('团队创建成功')
    }
    
    dialogVisible.value = false
    loadTeams()
  } catch (error) {
    const errorMessage = error.response?.data?.message || error.message || (isEdit.value ? '团队更新失败' : '团队创建失败')
    ElMessage.error(errorMessage)
  } finally {
    submitLoading.value = false
  }
}

// 查看团队详情
const viewTeamDetail = (team) => {
  router.push(`/teams/${team.id}`)
}

// 老师端：查看团队项目
const viewTeamProjects = (team) => {
  router.push({
    path: `/teams/${team.id}/projects`,
    query: { teamName: team.teamName }
  })
}

// 老师端：查看团队模块
const viewTeamModules = (team) => {
  router.push({
    path: `/teams/${team.id}/modules`,
    query: { teamName: team.teamName }
  })
}

// 分配职务
const assignRoles = async (team) => {
  currentTeam.value = team
  roleAssignDialogVisible.value = true
  
  try {
    // 加载团队成员
    const response = await getTeamStudents(team.id)
    currentTeamMembers.value = response.data || []
    
    // 保存原始职务用于回滚
    currentTeamMembers.value.forEach(member => {
      member.originalRole = member.role
    })
  } catch (error) {
    ElMessage.error('加载团队成员失败')
  }
}

// 打开创建团队对话框
const openCreateDialog = () => {
  isEdit.value = false
  currentTeam.value = null
  teamForm.teamName = ''
  teamForm.teacherId = null
  dialogVisible.value = true
}

// 打开邀请码对话框
const openInviteCodeDialog = async (team) => {
  currentTeam.value = team
  inviteCodeDialogVisible.value = true
  
  // 重置邀请码
  currentInviteCode.value = ''
  currentInviteCodeExpires.value = null
}

// 加载所有学生
const loadAllStudents = async () => {
  try {
    studentLoading.value = true
    const response = await getStudents()
    studentOptions.value = response.data || []
  } catch (error) {
    ElMessage.error('加载学生列表失败')
  } finally {
    studentLoading.value = false
  }
}

// 搜索学生
const searchStudents = async (query) => {
  if (!query) {
    // 如果没有查询词，加载所有学生
    await loadAllStudents()
    return
  }
  
  try {
    studentLoading.value = true
    const response = await getStudents()
    const filteredStudents = (response.data || []).filter(student =>
      student.realName.includes(query) || student.stdno.includes(query)
    )
    studentOptions.value = filteredStudents
  } catch (error) {
    ElMessage.error('搜索学生失败')
  } finally {
    studentLoading.value = false
  }
}

// 搜索教师
const searchTeachers = async (query) => {
  if (!query) return
  
  try {
    teacherLoading.value = true
    const response = await getTeachers()
    teacherOptions.value = (response.data || []).filter(teacher =>
      teacher.name.includes(query) || teacher.teacherNo.includes(query)
    )
  } catch (error) {
    ElMessage.error('搜索教师失败')
  } finally {
    teacherLoading.value = false
  }
}

// 生成邀请码
const generateInviteCode = async () => {
  try {
    generateLoading.value = true
    const response = await generateTeamInviteCode(currentTeam.value.id)
    currentInviteCode.value = response.data.inviteCode
    currentInviteCodeExpires.value = response.data.expiresAt
    ElMessage.success('邀请码生成成功')
  } catch (error) {
    ElMessage.error('生成邀请码失败')
  } finally {
    generateLoading.value = false
  }
}

// 复制邀请码
const copyInviteCode = async () => {
  try {
    await navigator.clipboard.writeText(currentInviteCode.value)
    ElMessage.success('邀请码已复制到剪贴板')
  } catch (error) {
    ElMessage.error('复制失败')
  }
}

// 处理加入团队
const handleJoinTeam = async () => {
  if (!joinTeamForm.inviteCode) {
    ElMessage.warning('请输入邀请码')
    return
  }
  
  // 验证邀请码格式
  if (joinTeamForm.inviteCode.length !== 8) {
    ElMessage.warning('邀请码必须是8位字符')
    return
  }
  
  try {
    joinTeamLoading.value = true
    const response = await joinTeamByInviteCode(joinTeamForm.inviteCode)
    
    if (response.code === 200) {
      ElMessage.success('成功加入团队，身份为：无')
      joinTeamDialogVisible.value = false
      
      // 重置表单
      joinTeamForm.inviteCode = ''
      
      // 刷新团队列表
      loadTeams()
    } else {
      ElMessage.error(response.message || '加入团队失败')
    }
  } catch (error) {
    console.error('加入团队失败:', error)
    
    if (error.response) {
      const status = error.response.status
      if (status === 401) {
        ElMessage.error('用户未登录，请重新登录')
      } else if (status === 400) {
        ElMessage.error(error.response.data?.message || '请求参数错误')
      } else if (status >= 500) {
        ElMessage.error('服务器错误，请稍后重试')
      } else {
        ElMessage.error(error.response.data?.message || '加入团队失败')
      }
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }
  } finally {
    joinTeamLoading.value = false
  }
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return new Date(dateTime).toLocaleString('zh-CN')
}

// 判断是否可以管理团队（只有CEO）
const canManageTeam = (team) => {
  const role = userRoles.value[team.id]
  return role === '总经理CEO'
}

// 判断是否可以解散团队（只有CEO）
const canDissolveTeam = (team) => {
  const role = userRoles.value[team.id]
  return role === '总经理CEO'
}

// 判断用户是否在团队中
const isInTeam = (team) => {
  const role = userRoles.value[team.id]
  return role && role !== null && role !== undefined
}

// 判断用户是否有待审核的申请
const hasPendingRequest = (team) => {
  return myJoinRequests.value.some(request => 
    request.teamId === team.id && request.status === 'PENDING'
  )
}

// 退出团队
const leaveTeam = async (team) => {
  try {
    await ElMessageBox.confirm('确定要退出该团队吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 调用退出团队API
    await removeStudentFromTeam(team.id, currentUserId.value)
    ElMessage.success('已退出团队')
    
    // 刷新团队列表
    loadTeams()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('退出团队失败')
    }
  }
}

// 成员管理
const manageMembers = async (team) => {
  try {
    const response = await getTeamStudents(team.id)
    if (response.code === 200) {
      currentTeamMembers.value = response.data
      memberManageDialogVisible.value = true
    } else {
      ElMessage.error('获取成员列表失败')
    }
  } catch (error) {
    ElMessage.error('获取成员列表失败')
  }
}

// 踢出成员
const kickMember = async (member) => {
  try {
    await ElMessageBox.confirm(`确定要踢出成员 ${member.studentName} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await removeTeamMember(member.teamId, member.studentId)
    if (response.code === 200) {
      ElMessage.success('成功踢出成员')
      // 刷新成员列表
      manageMembers({ id: member.teamId })
      // 刷新团队列表
      loadTeams()
    } else {
      ElMessage.error(response.message || '踢出成员失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('踢出成员失败')
    }
  }
}

// 解散团队
const handleDissolveTeam = async (team) => {
  try {
    await ElMessageBox.confirm(`确定要解散团队 "${team.teamName}" 吗？此操作不可撤销！`, '警告', {
      confirmButtonText: '确定解散',
      cancelButtonText: '取消',
      type: 'error'
    })
    
    const response = await dissolveTeam(team.id)
    if (response.code === 200) {
      ElMessage.success('团队已解散')
      // 刷新团队列表
      loadTeams()
    } else {
      ElMessage.error(response.message || '解散团队失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('解散团队失败')
    }
  }
}

// 获取职务标签类型
const getRoleTagType = (role) => {
  const roleTypes = {
    '创建者': 'danger',
    '总经理CEO': 'danger',
    '财务总监CFO': 'warning',
    '人资总监CHO': 'success',
    '运营总监COO': 'info',
    '技术总监CTO': 'primary',
    '信息总监CIO': 'primary',
    '市场总监CMO': 'success',
    '产品总监CPO': 'warning',
    '数据总监CDO': 'info',
    '安全总监CSO': 'danger',
    '行政总监CAO': 'info',
    '风险总监CRO': 'warning',
    '无': 'info'
  }
  return roleTypes[role] || 'info'
}

// 更新成员职务
const updateMemberRole = async (member) => {
  try {
    if (member.role && member.role !== member.originalRole) {
      // 使用新的API直接更新角色，而不是先移除再添加
      const response = await updateMemberRoleAPI(currentTeam.value.id, member.id, member.role)
      if (response.code === 200) {
        ElMessage.success('职务更新成功')
        // 刷新成员列表
        const response = await getTeamStudents(currentTeam.value.id)
        currentTeamMembers.value = response.data || []
      } else {
        throw new Error(response.message || '更新职务失败')
      }
    }
  } catch (error) {
    const errorMessage = error.response?.data?.message || error.message || '更新职务失败'
    ElMessage.error(errorMessage)
    // 恢复原职务
    member.role = member.originalRole
  }
}

// 移除成员
const removeMember = async (member) => {
  try {
    await ElMessageBox.confirm('确定要移除该成员吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await removeStudentFromTeam(currentTeam.value.id, member.id)
    ElMessage.success('移除成员成功')
    
    // 刷新成员列表
    const response = await getTeamStudents(currentTeam.value.id)
    currentTeamMembers.value = response.data || []
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('移除成员失败')
    }
  }
}

// 判断是否可以转移CEO（只有当前用户是CEO时才能转移）
const canTransferCEO = (member) => {
  return member.role === '总经理CEO' && userRoles.value[currentTeam.value.id] === '总经理CEO'
}

// 转移CEO
const transferCEO = async (member) => {
  // 获取可选择的团队成员（排除当前CEO）
  const availableMembers = currentTeamMembers.value.filter(m => m.role !== '总经理CEO')
  
  if (availableMembers.length === 0) {
    ElMessage.warning('没有可选择的团队成员')
    return
  }
  
  // 重置选中的新CEO
  selectedNewCEO.value = null
  // 显示转移CEO对话框
  transferCEODialogVisible.value = true
}

// 确认转移CEO
const confirmTransferCEO = async () => {
  if (!selectedNewCEO.value) {
    ElMessage.warning('请选择新的CEO')
    return
  }
  
  try {
    const response = await transferCEORole(currentTeam.value.id, parseInt(selectedNewCEO.value))
    if (response.code === 200) {
      ElMessage.success('CEO职位转移成功')
      // 关闭对话框
      transferCEODialogVisible.value = false
      // 刷新成员列表
      const response = await getTeamStudents(currentTeam.value.id)
      currentTeamMembers.value = response.data || []
      // 刷新团队列表
      loadTeams()
    } else {
      ElMessage.error(response.message || 'CEO职位转移失败')
    }
  } catch (error) {
    ElMessage.error('CEO职位转移失败')
  }
}

// 处理团队操作
const handleTeamAction = (command, team) => {
  switch (command) {
    case 'edit':
      isEdit.value = true
      currentTeam.value = team
      teamForm.teamName = team.teamName
      teamForm.isSearchable = team.isSearchable  // 设置可搜索状态
      dialogVisible.value = true
      break
    case 'assignRoles':
      assignRoles(team)
      break
    case 'delete':
      handleDissolveTeam(team)
      break
    case 'leave':
      leaveTeam(team)
      break
  }
}

// 删除团队
const handleDelete = async (team) => {
  try {
    await ElMessageBox.confirm('确定要删除该团队吗？删除后无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteTeam(team.id)
    ElMessage.success('团队删除成功')
    loadTeams()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('团队删除失败')
    }
  }
}

// 申请加入团队
const requestJoinTeam = async (team) => {
  currentTeam.value = team
  joinRequestMessage.value = ''
  joinRequestDialogVisible.value = true
}

// 提交加入申请
const submitJoinRequest = async () => {
  if (!joinRequestMessage.value.trim()) {
    ElMessage.warning('请输入申请理由')
    return
  }
  
  try {
    const response = await createJoinRequest(currentTeam.value.id, joinRequestMessage.value)
    if (response.code === 200) {
      ElMessage.success('申请提交成功，等待CEO审核')
      joinRequestDialogVisible.value = false
      loadMyJoinRequests()
    } else {
      ElMessage.error(response.message || '申请提交失败')
    }
  } catch (error) {
    ElMessage.error('申请提交失败')
  }
}

// 加载我的申请
const loadMyJoinRequests = async () => {
  try {
    const response = await getMyJoinRequests()
    if (response.code === 200) {
      myJoinRequests.value = response.data || []
    }
  } catch (error) {
    console.error('加载我的申请失败:', error)
  }
}

// 取消申请
const cancelJoinRequest = async (request) => {
  try {
    await ElMessageBox.confirm('确定要取消该申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await apiCancelJoinRequest(request.id)
    if (response.code === 200) {
      ElMessage.success('申请已取消')
      loadMyJoinRequests()
    } else {
      ElMessage.error(response.message || '取消申请失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消申请失败')
    }
  }
}

// 设置团队可搜索性
const toggleTeamSearchable = async (team) => {
  try {
    const newSearchable = !team.isSearchable
    const response = await setTeamSearchable(team.id, newSearchable)
    if (response.code === 200) {
      team.isSearchable = newSearchable
      ElMessage.success(newSearchable ? '团队已设为可搜索' : '团队已设为不可搜索')
    } else {
      ElMessage.error(response.message || '设置失败')
    }
  } catch (error) {
    ElMessage.error('设置失败')
  }
}

// 显示申请管理页面
const showJoinRequestsManagement = () => {
  console.log('showJoinRequestsManagement')
  joinRequestManagementVisible.value = true
  loadAllJoinRequests()
}

// 加载所有申请
const loadAllJoinRequests = async () => {
  try {
    requestManagementLoading.value = true
    // 这里需要获取当前用户管理的所有团队的申请
    // 暂时先加载我的团队的申请
    const response = await getTeamJoinRequests(teams.value[0]?.id)
    if (response.code === 200) {
      allJoinRequests.value = response.data || []
    }
  } catch (error) {
    ElMessage.error('加载申请失败')
  } finally {
    requestManagementLoading.value = false
  }
}

// 审核申请
const reviewJoinRequest = async (request, status) => {
  try {
    const responseMessage = status === 'APPROVED' ? '申请已通过' : '申请已拒绝'
    const response = await apiReviewJoinRequest(request.id, status, responseMessage)
    if (response.code === 200) {
      ElMessage.success('审核完成')
      loadAllJoinRequests()
    } else {
      ElMessage.error(response.message || '审核失败')
    }
  } catch (error) {
    ElMessage.error('审核失败')
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadTeams()
  loadTeachers()
  loadMyJoinRequests()
})
</script>

<style lang="scss" scoped>
.teams-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.team-card {
  background: var(--background-lighter);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  }
  
  .team-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
  }

  .team-title {
    display: flex;
    align-items: center;
    gap: 8px;
    
    h3 {
      margin: 0;
      color: var(--text-primary);
      font-size: 18px;
      font-weight: 600;
    }
  }
  
  .team-info {
    margin-bottom: 20px;
    
    .info-item {
      display: flex;
      align-items: center;
      margin-bottom: 8px;
      color: var(--text-regular);
      font-size: 14px;
      
      .el-icon {
        margin-right: 8px;
        color: var(--text-secondary);
      }
    }
  }
  
  .team-actions {
    display: flex;
     gap: 6px;
     flex-wrap: wrap;
     margin-top: 10px;
     align-items: center;
   }
   
   .team-actions .el-button {
     flex-shrink: 0;
     font-size: 12px;
     padding: 6px 12px;
  }
}

.search-bar {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  
  .search-input {
    flex: 1;
    max-width: 300px;
  }
}

.member-management {
  .add-member-section {
    margin-bottom: 30px;
    padding-bottom: 20px;
    border-bottom: 1px solid var(--border-lighter);
    
    h4 {
      margin-bottom: 15px;
      color: var(--text-primary);
    }
    
    .role-description {
      margin-bottom: 15px;
      
      .role-list {
        font-size: 12px;
        line-height: 1.6;
        
        div {
          margin-bottom: 4px;
        }
      }
    }
    
    .add-member-form {
      display: flex;
      gap: 15px;
      align-items: center;
      
      .student-select {
        flex: 1;
      }
      
      .role-select {
        width: 150px;
      }
    }
  }
  
  .member-list-section {
    h4 {
      margin-bottom: 15px;
      color: var(--text-primary);
    }
  }
}

.loading-container {
  padding: 20px;
}

// 响应式
@media (max-width: 768px) {
  .teams-grid {
    grid-template-columns: 1fr;
  }
  
  .search-bar {
    flex-direction: column;
    
    .search-input {
      max-width: none;
    }
  }
  
  .team-actions {
    flex-direction: column;
    align-items: stretch;
    gap: 8px;
    
    .el-button {
      width: 100%;
      justify-content: center;
    }
  }
  
  .add-member-form {
    flex-direction: column;
    align-items: stretch !important;
    
    .role-select {
      width: auto !important;
    }
  }
}

/* 邀请码相关样式 */
.invite-code-section {
  text-align: center;
}

.generate-section {
  margin: 20px 0;
}

.invite-code-display {
  margin: 20px 0;
}

.code-display {
  margin: 20px 0;
}

.code-input {
  font-size: 18px;
  font-weight: bold;
  letter-spacing: 2px;
}

.expire-info {
  margin-top: 10px;
}

.join-team-form {
  padding: 20px 0;
}

/* 搜索团队相关样式 */
.search-teams-section {
  margin-top: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  
  h3 {
    margin: 0;
    color: var(--text-primary);
  }
}

.searchable-team-card {
  border: 2px solid var(--border-lighter);
  
  &:hover {
    border-color: var(--primary-color);
  }
}

.join-request-form {
  .team-info {
    margin-bottom: 20px;
    padding: 15px;
    background: var(--background-lighter);
    border-radius: 8px;
    
    h4 {
      margin: 0 0 8px 0;
      color: var(--text-primary);
    }
    
    p {
      margin: 0;
      color: var(--text-regular);
      font-size: 14px;
    }
  }
}

.join-request-management {
  .el-table {
    margin-top: 10px;
  }
}

// 表单提示样式
.form-tip {
  margin-top: 8px;
  font-size: 12px;
  color: var(--text-secondary);
  line-height: 1.4;
}
</style>
