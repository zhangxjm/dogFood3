<template>
  <div class="hot-jobs-page">
    <JobList :is-hot="true" title="热门兼职" />
  </div>
</template>

<script setup>
import JobList from "@/views/jobs/JobList.vue";
</script>
