package com.example.onlineexaminationsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlineexaminationsystem.R;
import com.example.onlineexaminationsystem.model.Department;

import java.util.ArrayList;
import java.util.List;

public class DepartmentAdapter extends RecyclerView.Adapter<DepartmentAdapter.DeptViewHolder> {

    public interface OnDeptClickListener {
        void onEdit(Department dept);
        void onDelete(Department dept);
    }

    private List<Department> deptList = new ArrayList<>();
    private List<Department> allDepartments = new ArrayList<>();
    private final OnDeptClickListener listener;

    public DepartmentAdapter(OnDeptClickListener listener) {
        this.listener = listener;
    }

    public void setDepartments(List<Department> departments) {
        this.allDepartments = new ArrayList<>(departments);
        this.deptList = new ArrayList<>(departments);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        deptList = new ArrayList<>();
        for (Department department : allDepartments) {
            String searchable = (department.getName() + " " + department.getCode()).toLowerCase(java.util.Locale.ROOT);
            if (normalized.isEmpty() || searchable.contains(normalized)) deptList.add(department);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DeptViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dept_manage, parent, false);
        return new DeptViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeptViewHolder holder, int position) {
        Department d = deptList.get(position);
        holder.tvName.setText(d.getName());
        holder.tvDetails.setText("Code: " + d.getCode() + " | Duration: " + d.getYearsDuration() + " Years");

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(d);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(d);
        });
    }

    @Override
    public int getItemCount() {
        return deptList.size();
    }

    static class DeptViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDetails;
        com.google.android.material.button.MaterialButton btnEdit, btnDelete;

        public DeptViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvDeptName);
            tvDetails = itemView.findViewById(R.id.tvDeptDetails);
            btnEdit = itemView.findViewById(R.id.btnEditDept);
            btnDelete = itemView.findViewById(R.id.btnDeleteDept);
        }
    }
}
