<template>
  <StatPanel
    dimension="class"
    title="班级统计"
    desc="按成绩记录中的班级快照字段（school_year + class_name）聚合，与修改学生信息后的当前班级无关。"
  />
</template>

<script setup lang="ts">
import StatPanel from '@/components/StatPanel.vue'
</script>
