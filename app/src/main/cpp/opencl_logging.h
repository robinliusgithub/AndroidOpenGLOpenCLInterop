/*******************************************************************************
 * Copyright (c) 2021-2022 Glass Imaging Inc.
 * Author: Fabio Riccardi <fabio@glass-imaging.com>
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 ******************************************************************************/

#ifndef GLS_LOGGING_H
#define GLS_LOGGING_H

#include <android/log.h>
#include <iostream>
#include <sstream>

namespace gls {
namespace logging {

class LogStream {
public:
    LogStream(android_LogPriority priority, const std::string& tag) : priority_(priority), tag_(tag) {}
    
    // Move constructor
    LogStream(LogStream&& other) noexcept 
        : priority_(other.priority_), tag_(std::move(other.tag_)), stream_(std::move(other.stream_)) {}
    
    // Delete copy constructor and copy assignment
    LogStream(const LogStream&) = delete;
    LogStream& operator=(const LogStream&) = delete;
    LogStream& operator=(LogStream&&) = delete;
    
    ~LogStream() {
        __android_log_print(priority_, tag_.c_str(), "%s", stream_.str().c_str());
    }
    
    template<typename T>
    LogStream& operator<<(const T& value) {
        stream_ << value;
        return *this;
    }

    // Special handling for stream manipulators like std::endl
    LogStream& operator<<(std::ostream& (*manip)(std::ostream&)) {
        stream_ << manip;
        return *this;
    }

private:
    android_LogPriority priority_;
    std::string tag_;
    std::ostringstream stream_;
};

inline LogStream LogDebug(const std::string& tag) {
    return LogStream(ANDROID_LOG_DEBUG, tag);
}

inline LogStream LogInfo(const std::string& tag) {
    return LogStream(ANDROID_LOG_INFO, tag);
}

inline LogStream LogWarn(const std::string& tag) {
    return LogStream(ANDROID_LOG_WARN, tag);
}

inline LogStream LogError(const std::string& tag) {
    return LogStream(ANDROID_LOG_ERROR, tag);
}

}  // namespace logging
}  // namespace gls

#endif  // GLS_LOGGING_H
