package com.hmap.service;

import com.hmap.entity.Team;
import com.hmap.entity.Student;
import com.hmap.entity.Teacher;
import com.hmap.entity.TeamMember;
import com.hmap.entity.TeacherTeam;
import com.hmap.dto.StudentDTO;
import com.hmap.dto.TeamDTO;
import com.hmap.dto.InviteCodeResponse;
import com.hmap.util.EntityToDTOConverter;
import com.hmap.util.TeamDTOConverter;
import java.time.LocalDateTime;
import java.util.Random;
import com.hmap.repository.TeamRepository;
import com.hmap.repository.StudentRepository;
import com.hmap.repository.TeacherRepository;
import com.hmap.repository.TeamMemberRepository;
import com.hmap.repository.TeacherTeamRepository;
import com.hmap.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * 团队服务类
 */
@Service
@Transactional
public class TeamService {
    
    private static final Logger logger = LoggerFactory.getLogger(TeamService.class);
    
    @Autowired
    private TeamRepository teamRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private TeamMemberRepository teamMemberRepository;
    
    @Autowired
    private TeacherTeamRepository teacherTeamRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    /**
     * 创建团队
     */
    public Team createTeam(Team team, Integer creatorStudentId, Integer teacherId) {
        // 检查团队名称是否已存在
        if (teamRepository.existsByTeamName(team.getTeamName())) {
            throw new RuntimeException("团队名称已被占用");
        }
        
        // 检查创建者学生是否存在
        if (!studentRepository.existsById(creatorStudentId)) {
            throw new RuntimeException("创建者学生不存在");
        }
        
        // 检查指导老师是否存在
        if (!teacherRepository.existsById(teacherId)) {
            throw new RuntimeException("指导老师不存在");
        }
        
        // 设置创建者ID
        team.setCreatorStudentId(creatorStudentId);
        
        // 设置创建时间（确保不为空）
        team.setCreatedAt(LocalDateTime.now());
        
        // 设置可搜索性（确保默认为true）
        team.setIsSearchable(true);
        
        // 设置统计字段初始值
        team.setStudentCount(1); // 创建者自动成为成员
        team.setTeacherCount(1); // 必须有一个指导老师
        team.setProjectCount(0);
        
        // 保存团队
        Team savedTeam = teamRepository.save(team);
        
        // 创建者自动成为团队成员
        TeamMember teamMember = new TeamMember();
        TeamMember.TeamMemberId memberId = new TeamMember.TeamMemberId();
        memberId.setStudentId(creatorStudentId);
        memberId.setTeamId(savedTeam.getId());
        teamMember.setId(memberId);
        teamMember.setRole("总经理CEO"); // 创建者默认为总经理CEO
        teamMemberRepository.save(teamMember);
        
        // 添加指导老师
        TeacherTeam teacherTeam = new TeacherTeam();
        TeacherTeam.TeacherTeamId teacherTeamId = new TeacherTeam.TeacherTeamId();
        teacherTeamId.setTeacherId(teacherId);
        teacherTeamId.setTeamId(savedTeam.getId());
        teacherTeam.setId(teacherTeamId);
        teacherTeamRepository.save(teacherTeam);
        
        return savedTeam;
    }
    
    /**
     * 根据ID获取团队
     */
    public Optional<Team> getTeamById(Integer id) {
        return teamRepository.findById(id);
    }
    
    /**
     * 获取所有团队
     */
    public List<Team> getAllTeams() {
        List<Team> teams = teamRepository.findAll();

        // 只更新统计字段，不设置关联对象
        for (Team team : teams) {
            // 设置学生数量
            Long studentCount = teamMemberRepository.countByIdTeamId(team.getId());
            team.setStudentCount(studentCount != null ? studentCount.intValue() : 0);
            
            // 设置教师数量
            Long teacherCount = teacherTeamRepository.countByIdTeamId(team.getId());
            team.setTeacherCount(teacherCount != null ? teacherCount.intValue() : 0);
            
            // 设置项目数量
            Long projectCount = projectRepository.countByTeamId(team.getId());
            team.setProjectCount(projectCount != null ? projectCount.intValue() : 0);
        }
        
        return teams;
    }
    
    /**
     * 更新团队信息
     */
    public Team updateTeam(Team team) {
        if (!teamRepository.existsById(team.getId())) {
            throw new RuntimeException("团队不存在");
        }
        
        // 获取现有团队信息
        Team existingTeam = teamRepository.findById(team.getId()).orElse(null);
        if (existingTeam == null) {
            throw new RuntimeException("团队不存在");
        }
        
        // 如果团队名称发生变化，检查新名称是否已被占用
        if (!existingTeam.getTeamName().equals(team.getTeamName())) {
            if (teamRepository.existsByTeamName(team.getTeamName())) {
                throw new RuntimeException("团队名称已被占用");
            }
        }
        
        // 只更新允许修改的字段，保持关联关系不变
        existingTeam.setTeamName(team.getTeamName());
        existingTeam.setIsSearchable(team.getIsSearchable());
        
        return teamRepository.save(existingTeam);
    }
    
    /**
     * 删除团队
     */
    public void deleteTeam(Integer id) {
        if (!teamRepository.existsById(id)) {
            throw new RuntimeException("团队不存在");
        }
        teamRepository.deleteById(id);
    }
    
    /**
     * 添加学生到团队
     */
    public void addStudentToTeam(Integer teamId, Integer studentId, String role) {
        // 检查团队是否存在
        if (!teamRepository.existsById(teamId)) {
            throw new RuntimeException("团队不存在");
        }
        
        // 检查学生是否存在
        if (!studentRepository.existsById(studentId)) {
            throw new RuntimeException("学生不存在");
        }
        
        // 检查学生是否已经在团队中
        if (teamMemberRepository.existsByIdStudentIdAndIdTeamId(studentId, teamId)) {
            throw new RuntimeException("学生已在该团队中");
        }
        
        // 创建团队成员关系
        TeamMember teamMember = new TeamMember();
        TeamMember.TeamMemberId id = new TeamMember.TeamMemberId();
        id.setStudentId(studentId);
        id.setTeamId(teamId);
        teamMember.setId(id);
        teamMember.setRole(role);
        
        teamMemberRepository.save(teamMember);
        
        // 更新团队学生数量
        updateTeamStudentCount(teamId);
    }
    
    /**
     * 更新团队学生数量
     */
    private void updateTeamStudentCount(Integer teamId) {
        Team team = teamRepository.findById(teamId).orElse(null);
        if (team != null) {
            Long count = teamMemberRepository.countByIdTeamId(teamId);
            team.setStudentCount(count != null ? count.intValue() : 0);
            teamRepository.save(team);
        }
    }
    
    /**
     * 从团队中移除学生
     */
    public void removeStudentFromTeam(Integer teamId, Integer studentId) {
        if (!teamMemberRepository.existsByIdStudentIdAndIdTeamId(studentId, teamId)) {
            throw new RuntimeException("学生不在该团队中");
        }
        
        // 检查要移除的学生是否是CEO
        String studentRole = getUserRoleInTeam(teamId, studentId);
        if ("总经理CEO".equals(studentRole)) {
            throw new RuntimeException("CEO不能被踢出团队，如需更换CEO请使用职位转移功能");
        }
        
        teamMemberRepository.deleteByIdStudentIdAndIdTeamId(studentId, teamId);
        
        // 更新团队学生数量
        updateTeamStudentCount(teamId);
    }
    
    /**
     * 添加教师到团队
     */
    public void addTeacherToTeam(Integer teamId, Integer teacherId) {
        // 检查团队是否存在
        if (!teamRepository.existsById(teamId)) {
            throw new RuntimeException("团队不存在");
        }
        
        // 检查教师是否存在
        if (!teacherRepository.existsById(teacherId)) {
            throw new RuntimeException("教师不存在");
        }
        
        // 检查教师是否已经在指导该团队
        if (teacherTeamRepository.existsByIdTeacherIdAndIdTeamId(teacherId, teamId)) {
            throw new RuntimeException("教师已在指导该团队");
        }
        
        // 创建教师-团队关系
        TeacherTeam teacherTeam = new TeacherTeam();
        TeacherTeam.TeacherTeamId id = new TeacherTeam.TeacherTeamId();
        id.setTeacherId(teacherId);
        id.setTeamId(teamId);
        teacherTeam.setId(id);
        
        teacherTeamRepository.save(teacherTeam);
        
        // 更新团队教师数量
        updateTeamTeacherCount(teamId);
    }
    
    /**
     * 更新团队教师数量
     */
    private void updateTeamTeacherCount(Integer teamId) {
        Team team = teamRepository.findById(teamId).orElse(null);
        if (team != null) {
            Long count = teacherTeamRepository.countByIdTeamId(teamId);
            team.setTeacherCount(count != null ? count.intValue() : 0);
            teamRepository.save(team);
        }
    }
    
    /**
     * 从团队中移除教师
     */
    public void removeTeacherFromTeam(Integer teamId, Integer teacherId) {
        if (!teacherTeamRepository.existsByIdTeacherIdAndIdTeamId(teacherId, teamId)) {
            throw new RuntimeException("教师不在指导该团队");
        }
        
        teacherTeamRepository.deleteByIdTeacherIdAndIdTeamId(teacherId, teamId);
        
        // 更新团队教师数量
        updateTeamTeacherCount(teamId);
    }
    
    /**
     * 获取团队的所有学生
     */
    public List<Student> getTeamStudents(Integer teamId) {
        logger.info("查询团队 {} 的学生", teamId);
        List<Student> students = studentRepository.findByTeamId(teamId);
        logger.info("查询结果：{} 个学生", students.size());
        return students;
    }
    
    /**
     * 获取团队的所有学生（包含职位信息）
     */
    public List<StudentDTO> getTeamStudentsWithRoles(Integer teamId) {
        logger.info("查询团队 {} 的学生（包含职位）", teamId);
        
        // 获取团队成员关系
        List<TeamMember> teamMembers = teamMemberRepository.findByIdTeamId(teamId);
        logger.info("查询结果：{} 个团队成员", teamMembers.size());
        
        // 转换为StudentDTO并包含职位信息
        return teamMembers.stream()
            .map(teamMember -> {
                Student student = teamMember.getStudent();
                String role = teamMember.getRole();
                return EntityToDTOConverter.convertToStudentDTOWithRole(student, role);
            })
            .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 获取团队的所有教师
     */
    public List<Teacher> getTeamTeachers(Integer teamId) {
        return teacherRepository.findByTeamId(teamId);
    }
    
    
    /**
     * 根据学生ID获取团队
     */
    public List<Team> getTeamsByStudentId(Integer studentId) {
        return teamRepository.findByStudentId(studentId);
    }
    
    /**
     * 根据教师ID获取团队
     */
    public List<Team> getTeamsByTeacherId(Integer teacherId) {
        return teamRepository.findByTeacherId(teacherId);
    }

    /**
     * 生成邀请码
     */
    public InviteCodeResponse generateInviteCode(Integer teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("团队不存在"));

        // 生成8位随机邀请码
        String inviteCode = generateRandomCode(8);
        
        // 设置过期时间为24小时后
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);
        
        // 更新团队的邀请码
        team.setInviteCode(inviteCode);
        team.setInviteCodeExpiresAt(expiresAt);
        teamRepository.save(team);
        
        return new InviteCodeResponse(inviteCode, expiresAt, team.getTeamName());
    }

    /**
     * 通过邀请码加入团队
     */
    public void joinTeamByInviteCode(Integer studentId, String inviteCode) {
        // 验证邀请码格式
        if (inviteCode == null || inviteCode.trim().isEmpty()) {
            throw new RuntimeException("邀请码不能为空");
        }
        
        if (inviteCode.length() != 8) {
            throw new RuntimeException("邀请码格式不正确");
        }
        
        // 加入团队时默认为"无"身份
        String role = "无";
        
        // 查找邀请码对应的团队
        Team team = teamRepository.findByInviteCode(inviteCode)
                .orElseThrow(() -> new RuntimeException("邀请码无效"));

        // 检查邀请码是否过期
        if (team.getInviteCodeExpiresAt() == null || 
            team.getInviteCodeExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("邀请码已过期");
        }

        // 检查学生是否已经在团队中
        boolean alreadyInTeam = teamMemberRepository.existsByIdTeamIdAndIdStudentId(team.getId(), studentId);
        if (alreadyInTeam) {
            throw new RuntimeException("您已经是该团队的成员");
        }
        
        // 检查团队是否已满（假设最大15人）
        Long currentMemberCount = teamMemberRepository.countByIdTeamId(team.getId());
        if (currentMemberCount != null && currentMemberCount >= 15) {
            throw new RuntimeException("团队人数已满，无法加入");
        }

        // 添加学生到团队
        addStudentToTeam(team.getId(), studentId, role);
        
        // 使用邀请码后立即失效
        team.setInviteCode(null);
        team.setInviteCodeExpiresAt(null);
        teamRepository.save(team);
    }

    /**
     * 生成随机邀请码
     */
    private String generateRandomCode(int length) {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        
        for (int i = 0; i < length; i++) {
            code.append(characters.charAt(random.nextInt(characters.length())));
        }
        
        return code.toString();
    }

    /**
     * 检查用户是否可以管理团队（CEO）
     */
    public boolean canManageTeam(Integer teamId, Integer userId) {
        try {
            Team team = teamRepository.findById(teamId).orElse(null);
            if (team == null) {
                return false;
            }
            
            // 检查是否是团队创建者（创建者不能管理，只能解散）
            // if (team.getCreatorStudentId() != null && team.getCreatorStudentId().equals(userId)) {
            //     return true;
            // }
            
            // 检查是否是CEO
            Optional<TeamMember> teamMember = teamMemberRepository.findById(new TeamMember.TeamMemberId(userId, teamId));
            if (teamMember.isPresent() && "总经理CEO".equals(teamMember.get().getRole())) {
                return true;
            }
            
            return false;
        } catch (Exception e) {
            logger.error("检查团队管理权限失败", e);
            return false;
        }
    }

    /**
     * 获取用户在团队中的角色
     */
    public String getUserRoleInTeam(Integer teamId, Integer userId) {
        try {
            logger.info("获取用户团队角色 - teamId: {}, userId: {}", teamId, userId);
            
            Team team = teamRepository.findById(teamId).orElse(null);
            if (team == null) {
                logger.info("团队不存在 - teamId: {}", teamId);
                return null;
            }
            
            // 检查是否是团队创建者
            if (team.getCreatorStudentId() != null && team.getCreatorStudentId().equals(userId)) {
                logger.info("用户是团队创建者 - userId: {}, creatorStudentId: {}", userId, team.getCreatorStudentId());
                return "总经理CEO"; // 创建者默认为CEO
            }
            
            // 检查团队成员角色
            TeamMember.TeamMemberId teamMemberId = new TeamMember.TeamMemberId(userId, teamId);
            logger.info("查找团队成员关系 - teamMemberId: studentId={}, teamId={}", teamMemberId.getStudentId(), teamMemberId.getTeamId());
            
            Optional<TeamMember> teamMember = teamMemberRepository.findById(teamMemberId);
            if (teamMember.isPresent()) {
                logger.info("找到团队成员关系 - role: {}", teamMember.get().getRole());
                return teamMember.get().getRole();
            } else {
                logger.info("未找到团队成员关系 - teamId: {}, userId: {}", teamId, userId);
            }
            
            return null;
        } catch (Exception e) {
            logger.error("获取用户团队角色失败", e);
            return null;
        }
    }

    /**
     * 检查用户是否可以解散团队（只有团队创建者）
     */
    public boolean canDissolveTeam(Integer teamId, Integer userId) {
        try {
            Team team = teamRepository.findById(teamId).orElse(null);
            if (team == null) {
                return false;
            }
            
            // 只有团队创建者可以解散团队
            return team.getCreatorStudentId() != null && team.getCreatorStudentId().equals(userId);
        } catch (Exception e) {
            logger.error("检查团队解散权限失败", e);
            return false;
        }
    }

    /**
     * 解散团队
     */
    @Transactional
    public void dissolveTeam(Integer teamId) {
        try {
            Team team = teamRepository.findById(teamId)
                    .orElseThrow(() -> new RuntimeException("团队不存在"));
            
            // 删除所有团队成员关系
            teamMemberRepository.deleteByIdTeamId(teamId);
            
            // 删除所有教师团队关系
            teacherTeamRepository.deleteByIdTeamId(teamId);
            
            // 删除团队
            teamRepository.deleteById(teamId);
            
            logger.info("团队 {} 已解散", team.getTeamName());
        } catch (Exception e) {
            logger.error("解散团队失败", e);
            throw new RuntimeException("解散团队失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查用户是否可以查看团队信息（团队成员或指导老师）
     */
    public boolean canViewTeam(Integer teamId, Integer userId) {
        try {
            Team team = teamRepository.findById(teamId).orElse(null);
            if (team == null) {
                return false;
            }
            
            // 检查是否是团队成员
            TeamMember.TeamMemberId teamMemberId = new TeamMember.TeamMemberId(userId, teamId);
            if (teamMemberRepository.findById(teamMemberId).isPresent()) {
                return true;
            }
            
            // 检查是否是指导老师
            return teacherTeamRepository.existsByIdTeacherIdAndIdTeamId(userId, teamId);
        } catch (Exception e) {
            logger.error("检查团队查看权限失败", e);
            return false;
        }
    }
    
    /**
     * 检查用户是否可以管理模块（模块负责人或CEO/创建者）
     */
    public boolean canManageModule(Integer teamId, Integer userId, Integer moduleId) {
        try {
            // CEO和创建者可以管理所有模块
            if (canManageTeam(teamId, userId)) {
                return true;
            }
            
            // 检查是否是模块负责人
            // 这里需要根据实际的模块负责人字段来判断
            // 暂时返回true，后续需要根据Module实体的负责人字段来实现
            return true;
        } catch (Exception e) {
            logger.error("检查模块管理权限失败", e);
            return false;
        }
    }
    
    /**
     * 搜索所有可搜索的团队
     */
    public List<TeamDTO> searchAllTeams() {
        List<Team> teams = teamRepository.findByIsSearchableTrueOrderByCreatedAtDesc();
        return teams.stream()
                .map(TeamDTOConverter::convertToTeamDTO)
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 根据团队名称搜索可搜索的团队
     */
    public List<TeamDTO> searchTeamsByName(String teamName) {
        List<Team> teams;
        if (teamName == null || teamName.trim().isEmpty()) {
            teams = teamRepository.findByIsSearchableTrueOrderByCreatedAtDesc();
        } else {
            teams = teamRepository.findByTeamNameContainingAndIsSearchableTrueOrderByCreatedAtDesc(teamName.trim());
        }
        return teams.stream()
                .map(TeamDTOConverter::convertToTeamDTO)
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 设置团队是否可搜索
     */
    public TeamDTO setTeamSearchable(Integer teamId, Boolean isSearchable) {
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        if (!teamOpt.isPresent()) {
            throw new RuntimeException("团队不存在");
        }
        
        Team team = teamOpt.get();
        team.setIsSearchable(isSearchable);
        Team savedTeam = teamRepository.save(team);
        return TeamDTOConverter.convertToTeamDTO(savedTeam);
    }
    
    /**
     * 转让CEO角色
     */
    @Transactional
    public void transferCEORole(Integer teamId, Integer currentUserId, Integer targetStudentId) {
        // 检查团队是否存在
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("团队不存在"));
        
        // 检查当前用户是否是CEO
        String currentUserRole = getUserRoleInTeam(teamId, currentUserId);
        if (!"总经理CEO".equals(currentUserRole)) {
            throw new RuntimeException("只有CEO可以转让角色");
        }
        
        // 检查目标学生是否在团队中
        TeamMember.TeamMemberId targetMemberId = new TeamMember.TeamMemberId(targetStudentId, teamId);
        Optional<TeamMember> targetMemberOpt = teamMemberRepository.findById(targetMemberId);
        if (!targetMemberOpt.isPresent()) {
            throw new RuntimeException("目标学生不在该团队中");
        }
        
        // 不能转让给自己
        if (currentUserId.equals(targetStudentId)) {
            throw new RuntimeException("不能转让角色给自己");
        }
        
        // 检查目标学生是否已经是CEO
        String targetUserRole = getUserRoleInTeam(teamId, targetStudentId);
        if ("总经理CEO".equals(targetUserRole)) {
            throw new RuntimeException("目标学生已经是CEO");
        }
        
        // 获取当前CEO的角色记录
        TeamMember.TeamMemberId currentMemberId = new TeamMember.TeamMemberId(currentUserId, teamId);
        Optional<TeamMember> currentMemberOpt = teamMemberRepository.findById(currentMemberId);
        if (!currentMemberOpt.isPresent()) {
            throw new RuntimeException("当前用户不是团队成员");
        }
        
        TeamMember currentMember = currentMemberOpt.get();
        TeamMember targetMember = targetMemberOpt.get();
        
        // 交换角色
        String currentRole = currentMember.getRole();
        String targetRole = targetMember.getRole();
        
        currentMember.setRole(targetRole);
        targetMember.setRole(currentRole);
        
        teamMemberRepository.save(currentMember);
        teamMemberRepository.save(targetMember);
        
        logger.info("CEO角色转让成功 - 团队ID: {}, 原CEO: {}, 新CEO: {}", teamId, currentUserId, targetStudentId);
    }
    
    /**
     * 修改团队成员角色
     */
    @Transactional
    public void updateMemberRole(Integer teamId, Integer currentUserId, Integer targetStudentId, String newRole) {
        // 检查团队是否存在
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("团队不存在"));
        
        // 检查当前用户是否有权限修改角色（CEO或创建者）
        String currentUserRole = getUserRoleInTeam(teamId, currentUserId);
        if (!"总经理CEO".equals(currentUserRole) && !team.getCreatorStudentId().equals(currentUserId)) {
            throw new RuntimeException("只有CEO或团队创建者可以修改成员角色");
        }
        
        // 检查目标学生是否在团队中
        TeamMember.TeamMemberId targetMemberId = new TeamMember.TeamMemberId(targetStudentId, teamId);
        Optional<TeamMember> targetMemberOpt = teamMemberRepository.findById(targetMemberId);
        if (!targetMemberOpt.isPresent()) {
            throw new RuntimeException("目标学生不在该团队中");
        }
        
        // 如果要将CEO角色转让给其他人，使用专门的转让方法
        if ("总经理CEO".equals(newRole)) {
            transferCEORole(teamId, currentUserId, targetStudentId);
            return;
        }
        
        // 检查目标学生当前是否是CEO，如果是，则不允许直接修改为其他角色
        String targetUserRole = getUserRoleInTeam(teamId, targetStudentId);
        if ("总经理CEO".equals(targetUserRole)) {
            throw new RuntimeException("CEO角色不能直接修改，如需更换CEO请使用职位转移功能");
        }
        
        // 更新角色
        TeamMember targetMember = targetMemberOpt.get();
        targetMember.setRole(newRole);
        teamMemberRepository.save(targetMember);
        
        logger.info("成员角色修改成功 - 团队ID: {}, 学生ID: {}, 新角色: {}", teamId, targetStudentId, newRole);
    }
    
    /**
     * 获取团队成员角色列表
     */
    public List<TeamMember> getTeamMemberRoles(Integer teamId) {
        return teamMemberRepository.findByIdTeamId(teamId);
    }
}
