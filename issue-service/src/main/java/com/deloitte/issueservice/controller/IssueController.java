package com.deloitte.issueservice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.deloitte.issueservice.client.UserFeign;
import com.deloitte.issueservice.dto.IssueCreateDto;
import com.deloitte.issueservice.dto.IssueUpdateDto;
import com.deloitte.issueservice.exception.IssueNotFoundException;
import com.deloitte.issueservice.model.Issue;
import com.deloitte.issueservice.model.Status;
import com.deloitte.issueservice.service.IIssueService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/issues")
@Tag(name = "Issue", description = "APIs for managing issues")
public class IssueController {
    @Autowired
    private IIssueService issueService;

    @Autowired
    UserFeign userFeign;
    
    @Operation(summary = "Create a new issue", description = "Creates a new issue and returns the generated issue ID")
    @PostMapping("/create-issue")
    public ResponseEntity<?> createIssue(@Valid @RequestBody IssueCreateDto issueDto, @RequestBody Long userId) {

        Integer isUserAuthorized = userFeign.getUserRoleById(userId).getBody();

        if(isUserAuthorized == null || isUserAuthorized != 0) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User is not authorized to create an issue");
        }

        // Convert DTO to Entity
        Issue issue = new Issue();
        issue.setSummary(issueDto.getSummary());
        issue.setDescription(issueDto.getDescription());
        issue.setType(issueDto.getType());
        issue.setPriority(issueDto.getPriority());
        issue.setStatus(issueDto.getStatus() != null ? issueDto.getStatus() : Status.OPEN); // default to OPEN if not provided
        issue.setProject(issueDto.getProject());
        issue.setAssignee(issueDto.getAssignee());
        issue.setCreatedBy(userId);
        issue.setSprint(issueDto.getSprint());
        issue.setStoryPoint(issueDto.getStoryPoint());
        issue.setTags(issueDto.getTags());

        Long issueId = issueService.createNewIssue(issue);

        return ResponseEntity.status(HttpStatus.CREATED).body("Issue created successfully with ID: " + issueId);
    }

    @Operation(summary = "Get issue by ID", description = "Retrieves a specific issue by its ID")
    @GetMapping("/{issueId}")
    public ResponseEntity<Issue> getIssueById(@PathVariable Long issueId) {
        Issue issue = issueService.getIssueById(issueId);

        if (issue == null) {
            throw new IssueNotFoundException(issueId);
        }

        return ResponseEntity.ok(issue);
    }

    @Operation(summary = "Update an issue", description = "Updates an existing issue with the provided data")
    @PutMapping("/update-issue/{issueId}")
    public ResponseEntity<?> updateIssue(@PathVariable Long issueId, @Valid @RequestBody IssueUpdateDto issueUpdateDto, @RequestBody Long userId) {

        Integer isUserAuthorized = userFeign.getUserRoleById(userId).getBody();

        if(isUserAuthorized == null || isUserAuthorized != 0) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User is not authorized to update an issue");
        }


        Boolean updated = issueService.updateIssue(issueId, issueUpdateDto, userId);
        if (!updated) {
            throw new IssueNotFoundException(issueId);
        }
        return ResponseEntity.ok("Issue with ID: " + issueId + " updated successfully");
    }
    
    @Operation(summary = "Get all issues", description = "Retrieves all issues in the system")
    @GetMapping("/all-issue/{userId}")
    public ResponseEntity<?> getAllIssues(@PathVariable Long userId) {
        
        // Integer isUserAuthorized;

        try{
            userFeign.getUserRoleById(userId).getBody();
        } 
        catch(Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Wrong User ID or User is not authorized to view issues");
        }

        List<Issue> issues = issueService.getAllIssues();

        if(issues.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No issues found");
        }

        return ResponseEntity.ok(issues);
    }

    @Operation(summary = "Get issues by project ID", description = "Retrieves all issues for a specific project")
    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getIssuesByProjectId(@PathVariable Long projectId) {
        List<Issue> issues = issueService.getIssuesByProjectId(projectId);
        
        if(issues.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No issues found for project ID: " + projectId);
        }
        
        return ResponseEntity.ok(issues);
    }

    @Operation(summary = "Get issues by owner ID", description = "Retrieves all issues created by a specific user")
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<?> getIssuesByOwnerId(@PathVariable Long ownerId) {
        List<Issue> issues = issueService.getIssuesByOwnerId(ownerId);

        if(issues.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No issues found for owner ID: " + ownerId);
        }
        
        return ResponseEntity.ok(issues);
    }

    @Operation(summary = "Get issues by assignee ID", description = "Retrieves all issues assigned to a specific user")
    @GetMapping("/assignee/{assigneeId}")
    public ResponseEntity<?> getIssuesByAssigneeId(@PathVariable Long assigneeId) {
        List<Issue> issues = issueService.getIssuesByAssigneeId(assigneeId);

        if(issues.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No issues found for assignee ID: " + assigneeId);
        }

        return ResponseEntity.ok(issues);
    }

}