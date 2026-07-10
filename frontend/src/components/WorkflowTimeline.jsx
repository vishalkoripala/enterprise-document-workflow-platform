import React from 'react';
import { FileUp, Cpu, Database, FileText, UserCheck, Eye, CheckCircle, XCircle, AlertTriangle } from 'lucide-react';

const STAGES = [
  { status: 'UPLOADED', label: 'Uploaded', icon: FileUp },
  { status: 'CLASSIFIED', label: 'Classified', icon: Cpu },
  { status: 'TEXT_EXTRACTED', label: 'Extracted', icon: Database },
  { status: 'METADATA_EXTRACTED', label: 'Metadata', icon: FileText },
  { status: 'SUMMARY_GENERATED', label: 'AI Summarized', icon: FileText },
  { status: 'REVIEWER_ASSIGNED', label: 'Reviewer Assigned', icon: UserCheck },
  { status: 'REVIEW_STARTED', label: 'Under Review', icon: Eye },
  { status: 'REVIEW_COMPLETED', label: 'Complete', icon: CheckCircle } // Placeholder, will split dynamically
];

function WorkflowTimeline({ currentStatus }) {
  const getStatusIndex = (status) => {
    switch (status) {
      case 'UPLOADED': return 0;
      case 'CLASSIFIED': return 1;
      case 'TEXT_EXTRACTED': return 2;
      case 'METADATA_EXTRACTED': return 3;
      case 'SUMMARY_GENERATED': return 4;
      case 'REVIEWER_ASSIGNED': return 5;
      case 'REVIEW_STARTED': return 6;
      case 'APPROVED':
      case 'REJECTED':
      case 'CHANGES_REQUESTED': return 7;
      default: return -1;
    }
  };

  const currentIndex = getStatusIndex(currentStatus);

  const getFinalNodeConfig = () => {
    if (currentStatus === 'APPROVED') {
      return { icon: CheckCircle, label: 'Approved', class: 'completed', color: '#10b981' };
    } else if (currentStatus === 'REJECTED') {
      return { icon: XCircle, label: 'Rejected', class: 'rejected', color: '#ef4444' };
    } else if (currentStatus === 'CHANGES_REQUESTED') {
      return { icon: AlertTriangle, label: 'Changes Req.', class: 'changes', color: '#f59e0b' };
    }
    return { icon: CheckCircle, label: 'Complete', class: '', color: '' };
  };

  const finalNode = getFinalNodeConfig();

  return (
    <div className="timeline-flow">
      {STAGES.map((stage, idx) => {
        let StepIcon = stage.icon;
        let label = stage.label;
        let stepClass = '';

        if (idx === 7) {
          StepIcon = finalNode.icon;
          label = finalNode.label;
          if (currentIndex === 7) {
            stepClass = finalNode.class === 'completed' ? 'completed active' : 'active';
          }
        } else if (idx < currentIndex) {
          stepClass = 'completed';
        } else if (idx === currentIndex) {
          stepClass = 'active';
        }

        return (
          <div key={idx} className={`timeline-step ${stepClass}`}>
            <div 
              className="step-node"
              style={idx === 7 && currentIndex === 7 ? { borderColor: finalNode.color, backgroundColor: finalNode.color } : {}}
            >
              <StepIcon size={16} />
            </div>
            <span className="step-label">{label}</span>
          </div>
        );
      })}
    </div>
  );
}

export default WorkflowTimeline;
