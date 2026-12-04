package com.example.onlineexaminationsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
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
    private final OnDeptClickListener listener;

    public DepartmentAdapter(OnDeptClickListener listener) {
        this.listener = listener;
    }

    public void setDepartments(List<Department> departments) {
        this.deptList = departments;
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
        ImageButton btnEdit, btnDelete;

        public DeptViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvDeptName);
            tvDetails = itemView.findViewById(R.id.tvDeptDetails);
            btnEdit = itemView.findViewById(R.id.btnEditDept);
            btnDelete = itemView.findViewById(R.id.btnDeleteDept);
        }
    }
}
