import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import Rectangle
C="#1B365D"; L="#334E68"; F="#EEF2F7"
fig,ax=plt.subplots(figsize=(7.4,6.2),dpi=220); ax.set_xlim(0,100); ax.set_ylim(0,84); ax.axis('off')
LH=2.25
def box(x,y,w,name,attrs,ops=(),stereo=None):
    lines=len(attrs); h_name=LH*(2 if stereo else 1)+1.2; h_attr=LH*max(lines,1)+0.9; h_ops=(LH*len(ops)+0.9) if ops else 0
    top=y
    ax.add_patch(Rectangle((x,top-h_name),w,h_name,fc=F,ec=C,lw=1))
    t=(f"«{stereo}»\n" if stereo else "")+name
    ax.text(x+w/2,top-h_name/2,t,ha='center',va='center',fontsize=6.8,weight='bold',color=C)
    ax.add_patch(Rectangle((x,top-h_name-h_attr),w,h_attr,fc='white',ec=C,lw=1))
    for i,a in enumerate(attrs): ax.text(x+0.8,top-h_name-0.6-LH*(i+0.5),a,va='center',fontsize=5.9,family='DejaVu Sans Mono')
    if ops:
        ax.add_patch(Rectangle((x,top-h_name-h_attr-h_ops),w,h_ops,fc='white',ec=C,lw=1))
        for i,a in enumerate(ops): ax.text(x+0.8,top-h_name-h_attr-0.6-LH*(i+0.5),a,va='center',fontsize=5.9,family='DejaVu Sans Mono')
    return (x,top-h_name-h_attr-h_ops,w,h_name+h_attr+h_ops)
rc=box(35,62,30,"ReleaseCandidate",["- id: UUID","- projectId: String","- version: String","- authorId: String","- dataMigration: boolean","- firstApproverId: String","- status: ReleaseStatus"],["+ transitionTo(target)"])
rs=box(70,83,27,"ReleaseStatus",["DRAFT, READY,","PENDING_SECOND_APPROVAL,","APPROVED, DEPLOYED,","ROLLED_BACK, REJECTED"],["+ canTransitionTo(target)"],stereo="enumeration")
pm=box(2,62,26,"ProjectMembership",["- id: UUID","- projectId: String","- userId: String","- role: ProjectRole"])
pr=box(2,38,26,"ProjectRole",["DEVELOPER, APPROVER,","OPERATIONS"],stereo="enumeration")
ci=box(72,55,26,"ChecklistItem",["- id: UUID","- releaseId: UUID","- name: String","- status: ChecklistStatus","- required: boolean"])
cs=box(72,30,26,"ChecklistStatus",["PASSED, FAILED, PENDING"],stereo="enumeration")
ar=box(10,20,30,"ApprovalRecord",["- id: UUID","- releaseId: UUID","- approverId: String","- comment: String","- approvedAt: Instant"])
rr=box(56,20,30,"RollbackRecord",["- id: UUID","- releaseId: UUID","- actorId: String","- reason: String (max 500)","- rolledBackAt: Instant"])
def line(p,q,ml=None,mr=None,dashed=False,label=None,lp=None):
    ax.plot([p[0],q[0]],[p[1],q[1]],color=L,lw=0.9,ls=(0,(4,2)) if dashed else '-')
    if ml: ax.text(*ml[1],ml[0],fontsize=6,color=L)
    if mr: ax.text(*mr[1],mr[0],fontsize=6,color=L)
    if label: ax.text(*lp,label,fontsize=5.8,color=L,style='italic')
# RC bottom y
rcb=rc[1]
line((50,rcb),(25,20),("1",(45.5,rcb-2.3)),("0..*",(26,20.8)),label="approvals",lp=(33,31))
line((55,rcb),(71,20),("1",(55.8,rcb-2.3)),("0..1",(66.3,20.8)),label="rollback",lp=(64,31))
line((65,52),(72,52),("1",(65.6,52.7)),("0..*",(68.4,49.6)),label="checklist",lp=(65.3,54.2))
line((28,56),(35,56),("0..*",(28.3,56.6)),("0..*",(31.9,56.6)),dashed=True,label="same\nprojectId",lp=(29.0,50.6))
# dependency arrows to enums
ax.annotate("",xy=(70,77),xytext=(62,62.2),arrowprops=dict(arrowstyle='-|>',color=L,lw=0.8,ls='--'))
ax.annotate("",xy=(15,38),xytext=(15,pm[1]),arrowprops=dict(arrowstyle='-|>',color=L,lw=0.8,ls='--'))
ax.annotate("",xy=(85,30),xytext=(85,ci[1]),arrowprops=dict(arrowstyle='-|>',color=L,lw=0.8,ls='--'))
ax.text(50,-1.5,"References between entities are stored as ID fields (releaseId, projectId); there are no JPA associations.",ha='center',fontsize=5.8,color="#555555")
plt.savefig("class-diagram.png",bbox_inches='tight',pad_inches=0.08)
print(rc,pm,ci,ar,rr)
