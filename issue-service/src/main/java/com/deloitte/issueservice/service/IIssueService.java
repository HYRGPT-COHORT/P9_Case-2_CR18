package com.deloitte.issueservice.service;

import java.util.List;

import com.deloitte.issueservice.dto.IssueUpdateDto;
import com.deloitte.issueservice.model.Issue;

public interface IIssueService {
    Long createNewIssue(Issue issue);

    Issue getIssueById(Long issueId);

    Boolean updateIssue(Long issueId, IssueUpdateDto updatedIssue, Long userId);

    List<Issue> getAllIssues();

    List<Issue> getIssuesByProjectId(Long projectId);

    List<Issue> getIssuesByOwnerId(Long ownerId);

    List<Issue> getIssuesByAssigneeId(Long assigneeId);
}
