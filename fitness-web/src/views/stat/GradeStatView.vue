<template>
  <StatPanel
    dimension="grade"
    title="年级统计"
    desc="按成绩记录中的年级快照字段（school_year + grade）聚合，统计口径稳定，不受学生当前年级变更影响。"
  />
</template>

<script setup lang="ts">
import StatPanel from '@/components/StatPanel.vue'
</script>
