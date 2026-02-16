package com.deloitte.issueservice.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.deloitte.issueservice.dto.IssueUpdateDto;
import com.deloitte.issueservice.exception.UserNotValidException;
import com.deloitte.issueservice.model.Issue;
import com.deloitte.issueservice.repository.IssueRepository;

@Service
public class IssueService implements IIssueService {
    @Autowired
    private IssueRepository issueRepository;

    @Override
    public Long createNewIssue(Issue issue) {
        issue.setCreatedOn(LocalDate.now());
        issue.setLastUpdated(LocalDate.now());
        Issue newIssue = issueRepository.save(issue);
        return newIssue.getId();
    }

    @Override
    public List<Issue> getAllIssues() {
        return issueRepository.findAll();
    }

    @Override
    public Issue getIssueById(Long issueId) {
        Issue existingIssue = issueRepository.findById(issueId).orElse(null);
        return existingIssue;
    }

    @Override
    public List<Issue> getIssuesByAssigneeId(Long assigneeId) {
        return issueRepository.findByAssignee(assigneeId);
    }

    @Override
    public List<Issue> getIssuesByOwnerId(Long ownerId) {
        return issueRepository.findByCreatedBy(ownerId);
    }

    @Override
    public List<Issue> getIssuesByProjectId(Long projectId) {
        return issueRepository.findByProject(projectId);
    }

    @Override
    public Boolean updateIssue(Long issueId, IssueUpdateDto updatedIssue, Long userId) {
        Issue existingIssue = issueRepository.findById(issueId).orElse(null);

        if(userId != existingIssue.getCreatedBy()){
            throw new UserNotValidException("User is not authorized to update this issue");
        }

        if (updatedIssue.getSummary() != null) existingIssue.setSummary(updatedIssue.getSummary());
        if (updatedIssue.getDescription() != null) existingIssue.setDescription(updatedIssue.getDescription());
        if (updatedIssue.getType() != null) existingIssue.setType(updatedIssue.getType());
        if (updatedIssue.getPriority() != null) existingIssue.setPriority(updatedIssue.getPriority());
        if (updatedIssue.getStatus() != null) existingIssue.setStatus(updatedIssue.getStatus());
        if (updatedIssue.getAssignee() != null) existingIssue.setAssignee(updatedIssue.getAssignee());
        if (updatedIssue.getSprint() != null) existingIssue.setSprint(updatedIssue.getSprint());
        if (updatedIssue.getStoryPoint() != null) existingIssue.setStoryPoint(updatedIssue.getStoryPoint());
        
        existingIssue.setLastUpdated(LocalDate.now());
        existingIssue.setNotification(updatedIssue.getNotification());
        existingIssue.setNotificationMessage(updatedIssue.getNotificationMessage());

        issueRepository.save(existingIssue);
        return true;
    }
    
}
