# 엔티티 설계 문서

> 본 문서는 컴플라이언스 관리 시스템의 엔티티 설계를 설명한 것입니다.  
> 실제 구현 코드는 민감 정보를 제거하고 pseudo code 형태로 정리했습니다.

## 📋 목차

1. [설계 개요](#설계-개요)
2. [Polymorphic Association 설계](#polymorphic-association-설계)
3. [주요 엔티티 구조](#주요-엔티티-구조)
4. [연관관계 최적화](#연관관계-최적화)

## 설계 개요

### 도메인 구조

컴플라이언스 시스템은 다음과 같은 구조를 가집니다:

```
Template (템플릿)
  ├── ISO 27001 템플릿
  │   ├── FirstLevel (1뎁스)
  │   ├── SecondLevel (2뎁스) ← AssignmentNodeRegistry 연결
  │   ├── ThirdLevel (3뎁스)
  │   └── FourthLevel (4뎁스) ← ResponseNodeRegistry 연결
  └── ISMS-P 템플릿
      ├── FirstLevel (1뎁스)
      ├── SecondLevel (2뎁스) ← AssignmentNodeRegistry 연결
      ├── ThirdLevel (3뎁스)
      └── FourthLevel (4뎁스) ← ResponseNodeRegistry 연결
```

### 핵심 설계 개념

1. **Polymorphic Association**: 템플릿 타입과 무관하게 동작하는 중간 테이블
2. **Registry 패턴**: 담당자 할당과 응답 관리를 위한 레지스트리
3. **템플릿 불변성**: 템플릿 데이터는 `@Immutable`로 표시하여 변경 불가

## Polymorphic Association 설계

### 문제 상황

서로 다른 템플릿 타입(ISO 27001, ISMS-P)이 존재하지만, 담당자 할당과 응답 관리 기능은 공통적으로 필요합니다.

### 해결 방법

**중간 테이블(Registry) 도입:**
- `AssignmentNodeRegistry`: 담당자 할당을 위한 레지스트리
- `ResponseNodeRegistry`: 응답 관리를 위한 레지스트리

**다형성 연관관계:**
- 각 템플릿의 깊이별 엔티티가 Registry와 OneToOne 관계
- 하나의 Registry는 한 템플릿 타입과만 연결

### 엔티티 구조 (Pseudo Code)

```java
// AssignmentNodeRegistry - 다형성 연관관계 중심
@Entity
@Table(name = "assignment_node_registry")
public class AssignmentNodeRegistry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    // 템플릿과의 관계
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "template_id", nullable = false)
    private Template template;
    
    // ISO 27001 템플릿과의 관계 (둘 중 하나만 존재)
    @OneToOne(mappedBy = "assignmentNodeRegistry", fetch = FetchType.EAGER)
    private Iso27001SecondLevel iso27001SecondLevel;
    
    // ISMS-P 템플릿과의 관계 (둘 중 하나만 존재)
    @OneToOne(mappedBy = "assignmentNodeRegistry", fetch = FetchType.EAGER)
    private IsmsPSecondLevel ismsPSecondLevel;
    
    // 공통 관계 - 담당 업무
    @OneToMany(mappedBy = "assignmentNodeRegistry", fetch = FetchType.LAZY)
    private List<AssignWork> assignWorks;
    
    // 공통 관계 - 담당자 할당
    @OneToMany(mappedBy = "assignmentNodeRegistry", fetch = FetchType.LAZY)
    private List<ManagerAssignment> managerAssignments;
}

// ResponseNodeRegistry - 응답 관리 레지스트리
@Entity
@Table(name = "response_node_registry")
public class ResponseNodeRegistry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    // AssignmentNodeRegistry와의 관계
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assignment_node_registry_id", nullable = false)
    private AssignmentNodeRegistry assignmentNodeRegistry;
    
    // ISO 27001 템플릿과의 관계 (둘 중 하나만 존재)
    @OneToOne(mappedBy = "responseNodeRegistry", fetch = FetchType.EAGER)
    private Iso27001FourthLevel iso27001FourthLevel;
    
    // ISMS-P 템플릿과의 관계 (둘 중 하나만 존재)
    @OneToOne(mappedBy = "responseNodeRegistry", fetch = FetchType.EAGER)
    private IsmsPFourthLevel ismsPFourthLevel;
    
    // 공통 관계 - 응답
    @OneToMany(mappedBy = "responseNodeRegistry", fetch = FetchType.LAZY)
    private List<ComplianceResponse> complianceResponses;
}
```

## 주요 엔티티 구조

### Template 엔티티

```java
@Entity
@Table(name = "template_version")
@Immutable  // 템플릿은 불변
public class Template {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String templateName;
    private String revisionDate;
    
    // ISO 27001 템플릿 트리
    @OneToMany(mappedBy = "template", fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private Set<Iso27001FirstLevel> iso27001FirstLevels;
    
    // ISMS-P 템플릿 트리
    @OneToMany(mappedBy = "template", fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private Set<IsmsPFirstLevel> ismsPFirstLevels;
}
```

### 템플릿 깊이별 엔티티 (ISO 27001 예시)

```java
// FirstLevel - 1뎁스
@Entity
@Table(name = "ISO27001_1depth")
@Immutable
public class Iso27001FirstLevel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String number;
    private String content;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "template_id", nullable = false)
    private Template template;
    
    @OneToMany(mappedBy = "iso27001FirstLevel", fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private Set<Iso27001SecondLevel> iso27001SecondLevels;
}

// SecondLevel - 2뎁스 (AssignmentNodeRegistry와 연결)
@Entity
@Table(name = "ISO27001_2depth")
@Immutable
public class Iso27001SecondLevel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String number;
    private String content;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "first_level_id", nullable = false)
    private Iso27001FirstLevel iso27001FirstLevel;
    
    // Registry와의 관계
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assignment_node_registry_id", nullable = false)
    private AssignmentNodeRegistry assignmentNodeRegistry;
    
    @OneToMany(mappedBy = "iso27001SecondLevel", fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private Set<Iso27001ThirdLevel> iso27001ThirdLevels;
}

// ThirdLevel - 3뎁스
@Entity
@Table(name = "ISO27001_3depth")
@Immutable
public class Iso27001ThirdLevel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String number;
    private String content;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "second_level_id", nullable = false)
    private Iso27001SecondLevel iso27001SecondLevel;
    
    @OneToMany(mappedBy = "iso27001ThirdLevel", fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private Set<Iso27001FourthLevel> iso27001FourthLevels;
}

// FourthLevel - 4뎁스 (ResponseNodeRegistry와 연결)
@Entity
@Table(name = "ISO27001_4depth")
@Immutable
public class Iso27001FourthLevel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String content;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "third_level_id", nullable = false)
    private Iso27001ThirdLevel iso27001ThirdLevel;
    
    // Registry와의 관계
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "response_node_registry_id", nullable = false)
    private ResponseNodeRegistry responseNodeRegistry;
}
```

### ComplianceRequest 엔티티

```java
@Entity
@Table(name = "compliance_request")
@Audited  // 변경 이력 관리
public class ComplianceRequest extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    
    @Enumerated(EnumType.STRING)
    private ComplianceRequestStatus status;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "general_manager")
    private User generalManager;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "template_id", nullable = false)
    private Template template;
    
    // 관련 엔티티들
    @OneToMany(mappedBy = "complianceRequest", fetch = FetchType.LAZY)
    private List<Comment> comments;
    
    @OneToMany(mappedBy = "complianceRequest", fetch = FetchType.LAZY)
    private List<Change> changes;
    
    @OneToMany(mappedBy = "complianceRequest", fetch = FetchType.LAZY)
    private List<AssignWork> assignWorks;
    
    @OneToMany(mappedBy = "complianceRequest", fetch = FetchType.LAZY)
    private List<ManagerAssignment> managerAssignments;
}
```

### AssignWork 엔티티

```java
@Entity
@Table(name = "assign_work")
@Audited
public class AssignWork extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private LocalDateTime deadline;
    private Boolean isDone;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "compliance_request_id", nullable = false)
    private ComplianceRequest complianceRequest;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assignment_node_registry_id", nullable = false)
    private AssignmentNodeRegistry assignmentNodeRegistry;
}
```

### ComplianceResponse 엔티티

```java
@Entity
@Table(name = "compliance_response")
@Audited
public class ComplianceResponse extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    private ComplianceResponseAnswer answer;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "compliance_request_id", nullable = false)
    private ComplianceRequest complianceRequest;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "response_node_registry_id", nullable = false)
    private ResponseNodeRegistry responseNodeRegistry;
    
    @OneToMany(mappedBy = "complianceResponse", fetch = FetchType.LAZY)
    private List<ComplianceAttachment> files;
}
```

## 연관관계 최적화

### Lazy Loading 전략

**원칙:**
- `@OneToMany`: 기본적으로 `LAZY` 로딩
- `@ManyToOne`, `@OneToOne`: 필요한 경우에만 `EAGER` 로딩

**이유:**
- N+1 문제 방지
- 필요할 때만 데이터 로딩하여 성능 최적화

### Fetch Join 활용

**사용 사례:**
템플릿 트리 전체를 조회할 때 한 번의 쿼리로 모든 데이터를 가져옴

```java
// Repository 예시
@Query("""
    SELECT DISTINCT f FROM Iso27001FirstLevel f
    LEFT JOIN FETCH f.iso27001SecondLevels s
    LEFT JOIN FETCH s.iso27001ThirdLevels t
    LEFT JOIN FETCH t.iso27001FourthLevels fo
    WHERE f.id = :firstDepthId
    """)
Optional<Iso27001FirstLevel> findByIdWithTree(@Param("firstDepthId") Integer firstDepthId);
```

### Entity Graph 활용

**사용 사례:**
템플릿 타입별로 다른 엔티티 그래프 정의

```java
@Entity
@NamedEntityGraphs({
    @NamedEntityGraph(
        name = "Template.withIso27001",
        attributeNodes = @NamedAttributeNode("iso27001FirstLevels")
    ),
    @NamedEntityGraph(
        name = "Template.withIsmsP",
        attributeNodes = @NamedAttributeNode("ismsPFirstLevels")
    )
})
public class Template {
    // ...
}
```

### JPA Auditing

**BaseTimeEntity:**
```java
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseTimeEntity {
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "last_modified_at")
    private LocalDateTime lastModifiedAt;
}
```

**활용:**
- 모든 엔티티에 생성/수정 시간 자동 관리
- 낙관적 잠금(Optimistic Locking)에 활용

### Hibernate Envers

**변경 이력 관리:**
```java
@Entity
@Audited
public class ComplianceRequest {
    // 변경 이력이 자동으로 관리됨
}
```

**장점:**
- 엔티티 변경 이력을 자동으로 추적
- 감사(audit) 목적으로 활용 가능

## 설계 의사결정

### 1. Registry 패턴 선택 이유

**장점:**
- 템플릿 타입과 무관하게 공통 로직 처리 가능
- 새로운 템플릿 추가 시 Registry 구조 변경 불필요
- 코드 중복 제거

**단점:**
- 복잡한 연관관계로 인한 쿼리 최적화 필요
- Native Query 사용 필요

### 2. Immutable 템플릿 설계

**이유:**
- 템플릿 데이터는 거의 변경되지 않음
- 변경 이력 관리 불필요
- 성능 최적화 (캐싱 가능)

### 3. Lazy Loading 전략

**이유:**
- N+1 문제 방지
- 필요한 데이터만 로딩하여 성능 최적화
- 필요 시 Fetch Join으로 해결

## 성능 최적화

### 문제 상황

1. **N+1 문제**: 복잡한 연관관계로 인한 다중 쿼리 발생
2. **불필요한 JOIN**: JPA 자동 생성 쿼리의 비효율성
3. **템플릿 타입별 쿼리**: 타입별로 다른 테이블 조회 필요

### 해결 방법

1. **Fetch Join**: 필요한 경우 명시적으로 JOIN
2. **Entity Graph**: 쿼리 최적화
3. **Native Query**: 복잡한 경우 직접 최적화된 쿼리 작성
4. **Redis Cache**: 템플릿 데이터 캐싱


